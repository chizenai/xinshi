package com.xinshi.controller;

import com.xinshi.dto.ThoughtRequest;
import com.xinshi.entity.Thought;
import com.xinshi.service.ThoughtService;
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
@RequestMapping("/api/thoughts")
public class ThoughtController {

    @Autowired
    private ThoughtService thoughtService;

    @PostMapping
    public ResponseEntity<?> createThought(@RequestBody ThoughtRequest request) {
        try {
            Thought thought = thoughtService.createThought(request);
            return ResponseEntity.ok(thought);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/public")
    public ResponseEntity<Page<Thought>> getAllThoughts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(thoughtService.getAllThoughts(pageable));
    }

    @GetMapping("/public/following")
    public ResponseEntity<Page<Thought>> getFollowingThoughts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(thoughtService.getThoughtsFromFollowing(pageable));
    }

    @GetMapping("/public/category/{category}")
    public ResponseEntity<Page<Thought>> getThoughtsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(thoughtService.getThoughtsByCategory(category, pageable));
    }

    @GetMapping("/public/following/category/{category}")
    public ResponseEntity<Page<Thought>> getFollowingThoughtsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(thoughtService.getThoughtsFromFollowingByCategory(category, pageable));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<?> getThoughtById(@PathVariable Long id) {
        try {
            Thought thought = thoughtService.getThoughtById(id);
            return ResponseEntity.ok(thought);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/my")
    public ResponseEntity<List<Thought>> getMyThoughts() {
        return ResponseEntity.ok(thoughtService.getThoughtsByCurrentUser());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteThought(@PathVariable Long id) {
        try {
            thoughtService.deleteThought(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Thought deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
