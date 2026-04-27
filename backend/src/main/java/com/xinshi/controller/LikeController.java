package com.xinshi.controller;

import com.xinshi.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping("/toggle/{thoughtId}")
    public ResponseEntity<Map<String, Object>> toggleLike(@PathVariable Long thoughtId) {
        try {
            boolean isLiked = likeService.toggleLike(thoughtId);
            long likeCount = likeService.getLikeCount(thoughtId);
            Map<String, Object> result = new HashMap<>();
            result.put("isLiked", isLiked);
            result.put("likeCount", likeCount);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/public/check/{thoughtId}")
    public ResponseEntity<Map<String, Object>> checkLikeStatus(@PathVariable Long thoughtId) {
        boolean isLiked = likeService.isLikedByCurrentUser(thoughtId);
        long likeCount = likeService.getLikeCount(thoughtId);
        Map<String, Object> result = new HashMap<>();
        result.put("isLiked", isLiked);
        result.put("likeCount", likeCount);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/public/count/{thoughtId}")
    public ResponseEntity<Long> getLikeCount(@PathVariable Long thoughtId) {
        return ResponseEntity.ok(likeService.getLikeCount(thoughtId));
    }
}
