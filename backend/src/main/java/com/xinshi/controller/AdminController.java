package com.xinshi.controller;

import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = adminService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/search")
    public ResponseEntity<Page<User>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = adminService.searchUsers(keyword, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Long userId) {
        User user = adminService.getUserById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    @PostMapping("/users/{userId}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long userId) {
        try {
            adminService.toggleUserStatus(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/users/{userId}/role")
    public ResponseEntity<?> updateUserRole(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> request) {
        try {
            String roleStr = (String) request.get("role");
            User.Role role = User.Role.valueOf(roleStr.toUpperCase());
            adminService.updateUserRole(userId, role);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/thoughts")
    public ResponseEntity<Page<Thought>> getAllThoughts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Thought> thoughts = adminService.getAllThoughts(pageable);
        return ResponseEntity.ok(thoughts);
    }

    @GetMapping("/thoughts/status/{status}")
    public ResponseEntity<Page<Thought>> getThoughtsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        try {
            Thought.Status thoughtStatus = Thought.Status.valueOf(status.toUpperCase());
            Page<Thought> thoughts = adminService.getThoughtsByStatus(thoughtStatus, pageable);
            return ResponseEntity.ok(thoughts);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/thoughts/reported")
    public ResponseEntity<Page<Thought>> getReportedThoughts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Thought> thoughts = adminService.getReportedThoughts(pageable);
        return ResponseEntity.ok(thoughts);
    }

    @GetMapping("/thoughts/{thoughtId}")
    public ResponseEntity<Thought> getThoughtById(@PathVariable Long thoughtId) {
        Thought thought = adminService.getThoughtById(thoughtId);
        if (thought == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(thought);
    }

    @GetMapping("/users/{userId}/thoughts")
    public ResponseEntity<List<Thought>> getThoughtsByUserId(@PathVariable Long userId) {
        List<Thought> thoughts = adminService.getThoughtsByUserId(userId);
        return ResponseEntity.ok(thoughts);
    }

    @PostMapping("/thoughts/{thoughtId}/approve")
    public ResponseEntity<?> approveThought(@PathVariable Long thoughtId) {
        try {
            adminService.approveThought(thoughtId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/thoughts/{thoughtId}/reject")
    public ResponseEntity<?> rejectThought(@PathVariable Long thoughtId) {
        try {
            adminService.rejectThought(thoughtId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/thoughts/{thoughtId}")
    public ResponseEntity<?> deleteThought(@PathVariable Long thoughtId) {
        try {
            adminService.deleteThought(thoughtId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
