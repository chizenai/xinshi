package com.xinshi.repository;

import com.xinshi.entity.Thought;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ThoughtRepository extends JpaRepository<Thought, Long> {
    Page<Thought> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Thought> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    List<Thought> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query(value = "SELECT * FROM thoughts WHERE status = 'APPROVED' ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Thought findRandomThought();
    
    @Query(value = "SELECT * FROM thoughts WHERE status = 'APPROVED' AND id != ?1 ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Thought findRandomThoughtExcludingId(Long excludeId);
    
    Page<Thought> findByStatusOrderByCreatedAtDesc(Thought.Status status, Pageable pageable);
    
    Page<Thought> findByStatusAndCategoryOrderByCreatedAtDesc(Thought.Status status, String category, Pageable pageable);
    
    @Query("SELECT t FROM Thought t WHERE t.status = :status AND t.user.id IN :userIds ORDER BY t.createdAt DESC")
    Page<Thought> findByStatusAndUserIdInOrderByCreatedAtDesc(@Param("status") Thought.Status status, @Param("userIds") List<Long> userIds, Pageable pageable);
    
    @Query("SELECT t FROM Thought t WHERE t.status = :status AND t.user.id IN :userIds AND t.category = :category ORDER BY t.createdAt DESC")
    Page<Thought> findByStatusAndUserIdInAndCategoryOrderByCreatedAtDesc(@Param("status") Thought.Status status, @Param("userIds") List<Long> userIds, @Param("category") String category, Pageable pageable);
    
    @Query("SELECT t FROM Thought t WHERE t.user.id = :userId ORDER BY t.createdAt DESC")
    Page<Thought> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Thought t WHERE t.user.id = :userId AND t.createdAt BETWEEN :start AND :end")
    long countByUserIdAndCreatedAtBetween(@Param("userId") Long userId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT t.category, COUNT(t) FROM Thought t WHERE t.user.id = :userId AND t.createdAt BETWEEN :start AND :end GROUP BY t.category")
    List<Object[]> countByUserIdAndCreatedAtBetweenGroupByCategory(@Param("userId") Long userId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT FUNCTION('DATE_FORMAT', t.createdAt, '%Y-%m'), COUNT(t) FROM Thought t WHERE t.user.id = :userId AND t.createdAt >= :sixMonthsAgo GROUP BY FUNCTION('DATE_FORMAT', t.createdAt, '%Y-%m') ORDER BY FUNCTION('DATE_FORMAT', t.createdAt, '%Y-%m') ASC")
    List<Object[]> countByUserIdLastSixMonths(@Param("userId") Long userId, @Param("sixMonthsAgo") LocalDateTime sixMonthsAgo);
    
    Page<Thought> findByReportedCountGreaterThanOrderByReportedCountDesc(int reportedCount, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Thought t WHERE t.createdAt BETWEEN :start AND :end")
    long countByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT t.category, COUNT(t) FROM Thought t WHERE t.createdAt BETWEEN :start AND :end GROUP BY t.category")
    List<Object[]> countByCreatedAtBetweenGroupByCategory(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    long countByStatus(Thought.Status status);
}
