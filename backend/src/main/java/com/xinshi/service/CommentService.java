package com.xinshi.service;

import com.xinshi.dto.CommentRequest;
import com.xinshi.entity.Comment;
import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ThoughtService thoughtService;

    @Autowired
    private UserService userService;

    @Transactional
    public Comment createComment(CommentRequest request) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User not authenticated");
        }

        Thought thought = thoughtService.getThoughtById(request.getThoughtId());

        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setThought(thought);
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);
        thoughtService.incrementCommentCount(thought.getId());

        return savedComment;
    }

    public List<Comment> getCommentsByThoughtId(Long thoughtId) {
        return commentRepository.findByThoughtIdOrderByCreatedAtDesc(thoughtId);
    }

    public List<Comment> getCommentsByCurrentUser() {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User not authenticated");
        }
        return commentRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }
}
