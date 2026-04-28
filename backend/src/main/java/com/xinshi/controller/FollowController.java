package com.xinshi.controller;

import com.xinshi.entity.User;
import com.xinshi.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follows")
public class FollowController {

    @Autowired
    private FollowService followService;

    @PostMapping("/{userId}")
    public ResponseEntity<?> follow(@PathVariable Long userId) {
        try {
            followService.follow(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Followed successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> unfollow(@PathVariable Long userId) {
        try {
            followService.unfollow(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Unfollowed successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/check/{userId}")
    public ResponseEntity<?> isFollowing(@PathVariable Long userId) {
        boolean isFollowing = followService.isFollowing(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("isFollowing", isFollowing);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/following")
    public ResponseEntity<List<User>> getFollowing() {
        try {
            List<User> following = followService.getFollowing();
            return ResponseEntity.ok(following);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/followers")
    public ResponseEntity<List<User>> getFollowers() {
        try {
            List<User> followers = followService.getFollowers();
            return ResponseEntity.ok(followers);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/public/{userId}/following")
    public ResponseEntity<List<User>> getFollowingByUserId(@PathVariable Long userId) {
        List<User> following = followService.getFollowingByUserId(userId);
        return ResponseEntity.ok(following);
    }

    @GetMapping("/public/{userId}/followers")
    public ResponseEntity<List<User>> getFollowersByUserId(@PathVariable Long userId) {
        List<User> followers = followService.getFollowersByUserId(userId);
        return ResponseEntity.ok(followers);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("followingCount", followService.getFollowingCount());
        stats.put("followerCount", followService.getFollowerCount());
        return ResponseEntity.ok(stats);
    }
}
