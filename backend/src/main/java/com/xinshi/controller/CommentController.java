package com.xinshi.controller;

import com.xinshi.dto.CommentRequest;
import com.xinshi.entity.Comment;
import com.xinshi.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<?> createComment(@RequestBody CommentRequest request) {
        try {
            Comment comment = commentService.createComment(request);
            return ResponseEntity.ok(comment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/public/thought/{thoughtId}")
    public ResponseEntity<List<Comment>> getCommentsByThoughtId(@PathVariable Long thoughtId) {
        return ResponseEntity.ok(commentService.getCommentsByThoughtId(thoughtId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<Comment>> getMyComments() {
        return ResponseEntity.ok(commentService.getCommentsByCurrentUser());
    }
}
