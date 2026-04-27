package com.xinshi.controller;

import com.xinshi.entity.Thought;
import com.xinshi.service.ThoughtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {

    private static final List<String> CATEGORIES = Arrays.asList(
            "工作", "学习", "社交", "家庭", "爱情", "友情", "生活", "其他"
    );

    @Autowired
    private ThoughtService thoughtService;

    @GetMapping("/categories/public")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(CATEGORIES);
    }

    @GetMapping("/random/public")
    public ResponseEntity<Thought> getRandomThought() {
        Thought thought = thoughtService.getRandomThought();
        if (thought == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(thought);
    }

    @GetMapping("/random")
    public ResponseEntity<Thought> getRandomThoughtExcludingCurrentUser() {
        Thought thought = thoughtService.getRandomThoughtExcludingCurrentUser();
        if (thought == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(thought);
    }
}
