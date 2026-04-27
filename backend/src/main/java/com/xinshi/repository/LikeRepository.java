package com.xinshi.repository;

import com.xinshi.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByThoughtIdAndUserId(Long thoughtId, Long userId);
    boolean existsByThoughtIdAndUserId(Long thoughtId, Long userId);
    long countByThoughtId(Long thoughtId);
    void deleteByThoughtIdAndUserId(Long thoughtId, Long userId);
}
