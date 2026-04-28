package com.xinshi.service;

import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.ThoughtRepository;
import com.xinshi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ThoughtRepository thoughtRepository;

    @Autowired
    private UserService userService;

    private void checkAdminPermission() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Access denied: Admin role required");
        }
    }

    public Page<User> getAllUsers(Pageable pageable) {
        checkAdminPermission();
        return userRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<User> searchUsers(String keyword, Pageable pageable) {
        checkAdminPermission();
        return userRepository.searchUsers(keyword, pageable);
    }

    @Transactional
    public void toggleUserStatus(Long userId) {
        checkAdminPermission();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(!user.getIsActive());
        userRepository.save(user);
    }

    @Transactional
    public void updateUserRole(Long userId, User.Role role) {
        checkAdminPermission();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(role);
        userRepository.save(user);
    }

    public Page<Thought> getAllThoughts(Pageable pageable) {
        checkAdminPermission();
        return thoughtRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<Thought> getThoughtsByStatus(Thought.Status status, Pageable pageable) {
        checkAdminPermission();
        return thoughtRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    public Page<Thought> getReportedThoughts(Pageable pageable) {
        checkAdminPermission();
        return thoughtRepository.findByReportedCountGreaterThanOrderByReportedCountDesc(0, pageable);
    }

    @Transactional
    public void approveThought(Long thoughtId) {
        checkAdminPermission();
        Thought thought = thoughtRepository.findById(thoughtId)
                .orElseThrow(() -> new RuntimeException("Thought not found"));
        thought.setStatus(Thought.Status.APPROVED);
        thoughtRepository.save(thought);
    }

    @Transactional
    public void rejectThought(Long thoughtId) {
        checkAdminPermission();
        Thought thought = thoughtRepository.findById(thoughtId)
                .orElseThrow(() -> new RuntimeException("Thought not found"));
        thought.setStatus(Thought.Status.REJECTED);
        thoughtRepository.save(thought);
    }

    @Transactional
    public void deleteThought(Long thoughtId) {
        checkAdminPermission();
        thoughtRepository.deleteById(thoughtId);
    }

    public User getUserById(Long userId) {
        checkAdminPermission();
        return userRepository.findById(userId).orElse(null);
    }

    public Thought getThoughtById(Long thoughtId) {
        checkAdminPermission();
        return thoughtRepository.findById(thoughtId).orElse(null);
    }

    public List<Thought> getThoughtsByUserId(Long userId) {
        checkAdminPermission();
        return thoughtRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
