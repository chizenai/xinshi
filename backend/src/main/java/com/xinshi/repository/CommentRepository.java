package com.xinshi.repository;

import com.xinshi.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByThoughtIdOrderByCreatedAtDesc(Long thoughtId);
    List<Comment> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByThoughtId(Long thoughtId);
}
