package com.xinshi.service;

import com.xinshi.entity.Report;
import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.ReportRepository;
import com.xinshi.repository.ThoughtRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private ThoughtRepository thoughtRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public Report createReport(Long thoughtId, String reason, String description) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        Thought thought = thoughtRepository.findById(thoughtId)
                .orElseThrow(() -> new RuntimeException("Thought not found"));
        
        Report report = new Report();
        report.setThoughtId(thoughtId);
        report.setReporterId(currentUser.getId());
        report.setReason(reason);
        report.setDescription(description);
        report.setStatus(Report.Status.PENDING);
        
        thought.setReportedCount(thought.getReportedCount() + 1);
        thoughtRepository.save(thought);
        
        return reportRepository.save(report);
    }

    public Page<Report> getAllReports(Pageable pageable) {
        return reportRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<Report> getPendingReports(Pageable pageable) {
        return reportRepository.findByStatusOrderByCreatedAtDesc(Report.Status.PENDING, pageable);
    }

    @Transactional
    public void resolveReport(Long reportId, boolean approve) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        
        Thought thought = thoughtRepository.findById(report.getThoughtId())
                .orElseThrow(() -> new RuntimeException("Thought not found"));
        
        if (approve) {
            thought.setStatus(Thought.Status.REJECTED);
            report.setStatus(Report.Status.RESOLVED);
        } else {
            report.setStatus(Report.Status.DISMISSED);
        }
        
        thoughtRepository.save(thought);
        reportRepository.save(report);
    }

    public long getPendingCount() {
        return reportRepository.countByStatus(Report.Status.PENDING);
    }
}
