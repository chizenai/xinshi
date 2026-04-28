package com.xinshi.repository;

import com.xinshi.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    
    Page<Report> findByStatusOrderByCreatedAtDesc(Report.Status status, Pageable pageable);
    
    Page<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    List<Report> findByThoughtId(Long thoughtId);
    
    long countByStatus(Report.Status status);
}
