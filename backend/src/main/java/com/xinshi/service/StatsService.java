package com.xinshi.service;

import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.ThoughtRepository;
import com.xinshi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;

@Service
public class StatsService {

    @Autowired
    private ThoughtRepository thoughtRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public Map<String, Object> getMonthlyReport(int year, int month) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate firstDay = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();
        
        LocalDateTime start = firstDay.atStartOfDay();
        LocalDateTime end = lastDay.atTime(LocalTime.MAX);
        
        Map<String, Object> report = new HashMap<>();
        
        long totalThoughts = thoughtRepository.countByUserIdAndCreatedAtBetween(currentUser.getId(), start, end);
        report.put("totalThoughts", totalThoughts);
        
        List<Object[]> categoryStats = thoughtRepository.countByUserIdAndCreatedAtBetweenGroupByCategory(
                currentUser.getId(), start, end);
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (Object[] row : categoryStats) {
            categoryCounts.put((String) row[0], (Long) row[1]);
        }
        report.put("categoryStats", categoryCounts);
        
        String dominantCategory = categoryCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("无");
        report.put("dominantCategory", dominantCategory);
        
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        List<Object[]> lastSixMonths = thoughtRepository.countByUserIdLastSixMonths(currentUser.getId(), sixMonthsAgo);
        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        for (Object[] row : lastSixMonths) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", row[0]);
            item.put("count", row[1]);
            monthlyTrend.add(item);
        }
        report.put("monthlyTrend", monthlyTrend);
        
        return report;
    }

    public Map<String, Object> getCurrentUserStats() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        
        long thisMonthCount = thoughtRepository.countByUserIdAndCreatedAtBetween(
                currentUser.getId(), startOfMonth, now);
        stats.put("thisMonthThoughts", thisMonthCount);
        
        List<Thought> allThoughts = thoughtRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        stats.put("totalThoughts", allThoughts.size());
        
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (Thought thought : allThoughts) {
            categoryCounts.merge(thought.getCategory(), 1L, Long::sum);
        }
        stats.put("categoryDistribution", categoryCounts);
        
        int totalLikes = allThoughts.stream().mapToInt(Thought::getLikeCount).sum();
        int totalComments = allThoughts.stream().mapToInt(Thought::getCommentCount).sum();
        stats.put("totalLikes", totalLikes);
        stats.put("totalComments", totalComments);
        
        return stats;
    }

    public Map<String, Object> getOverallStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfYear = now.withMonth(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        
        stats.put("totalUsers", userRepository.count());
        stats.put("totalThoughts", thoughtRepository.count());
        stats.put("approvedThoughts", thoughtRepository.countByStatus(Thought.Status.APPROVED));
        stats.put("pendingThoughts", thoughtRepository.countByStatus(Thought.Status.PENDING));
        stats.put("rejectedThoughts", thoughtRepository.countByStatus(Thought.Status.REJECTED));
        
        stats.put("thisMonthThoughts", thoughtRepository.countByCreatedAtBetween(startOfMonth, now));
        stats.put("thisYearThoughts", thoughtRepository.countByCreatedAtBetween(startOfYear, now));
        
        List<Object[]> categoryStats = thoughtRepository.countByCreatedAtBetweenGroupByCategory(startOfYear, now);
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (Object[] row : categoryStats) {
            categoryCounts.put((String) row[0], (Long) row[1]);
        }
        stats.put("yearlyCategoryStats", categoryCounts);
        
        return stats;
    }
}
