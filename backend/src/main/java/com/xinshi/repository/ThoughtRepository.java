package com.xinshi.repository;

import com.xinshi.entity.Thought;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThoughtRepository extends JpaRepository<Thought, Long> {
    Page<Thought> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Thought> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    List<Thought> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query(value = "SELECT * FROM thoughts ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Thought findRandomThought();
    
    @Query(value = "SELECT * FROM thoughts WHERE id != ?1 ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Thought findRandomThoughtExcludingId(Long excludeId);
}
