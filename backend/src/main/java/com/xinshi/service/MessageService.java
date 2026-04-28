package com.xinshi.service;

import com.xinshi.entity.Message;
import com.xinshi.entity.User;
import com.xinshi.repository.MessageRepository;
import com.xinshi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public Message sendMessage(Long receiverId, String content) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        if (currentUser.getId().equals(receiverId)) {
            throw new RuntimeException("Cannot send message to yourself");
        }
        
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("Message content cannot be empty");
        }
        
        Message message = new Message();
        message.setSenderId(currentUser.getId());
        message.setReceiverId(receiverId);
        message.setContent(content.trim());
        message.setIsRead(false);
        
        return messageRepository.save(message);
    }

    public List<Message> getConversation(Long otherUserId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        List<Message> messages = messageRepository.findConversation(currentUser.getId(), otherUserId);
        
        markAsRead(otherUserId);
        
        return messages;
    }

    @Transactional
    public void markAsRead(Long senderId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return;
        }
        
        List<Message> unreadMessages = messageRepository.findConversation(currentUser.getId(), senderId)
                .stream()
                .filter(m -> !m.getIsRead() && m.getReceiverId().equals(currentUser.getId()))
                .toList();
        
        for (Message message : unreadMessages) {
            message.setIsRead(true);
            messageRepository.save(message);
        }
    }

    public List<Map<String, Object>> getConversationList() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        List<Long> partnerIds = messageRepository.findConversationPartners(currentUser.getId());
        List<Map<String, Object>> conversations = new ArrayList<>();
        
        for (Long partnerId : partnerIds) {
            User partner = userRepository.findById(partnerId).orElse(null);
            if (partner == null) continue;
            
            List<Message> messages = messageRepository.findLatestMessages(currentUser.getId(), partnerId);
            Message latestMessage = messages.isEmpty() ? null : messages.get(0);
            long unreadCount = messageRepository.countUnreadFromSender(currentUser.getId(), partnerId);
            
            Map<String, Object> conversation = new HashMap<>();
            conversation.put("partnerId", partnerId);
            conversation.put("partnerUsername", partner.getUsername());
            conversation.put("partnerAvatar", partner.getAvatar());
            conversation.put("latestMessage", latestMessage != null ? latestMessage.getContent() : "");
            conversation.put("latestMessageTime", latestMessage != null ? latestMessage.getCreatedAt() : null);
            conversation.put("unreadCount", unreadCount);
            
            conversations.add(conversation);
        }
        
        return conversations;
    }

    public long getUnreadCount() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return 0;
        }
        return messageRepository.countByReceiverIdAndIsReadFalse(currentUser.getId());
    }
}
