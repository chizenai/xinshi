package com.xinshi.controller;

import com.xinshi.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/monthly-report")
    public ResponseEntity<?> getMonthlyReport(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        try {
            LocalDate now = LocalDate.now();
            int actualYear = (year != null) ? year : now.getYear();
            int actualMonth = (month != null) ? month : now.getMonthValue();
            
            Map<String, Object> report = statsService.getMonthlyReport(actualYear, actualMonth);
            return ResponseEntity.ok(report);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my-stats")
    public ResponseEntity<?> getCurrentUserStats() {
        try {
            Map<String, Object> stats = statsService.getCurrentUserStats();
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/overall")
    public ResponseEntity<?> getOverallStats() {
        try {
            Map<String, Object> stats = statsService.getOverallStats();
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
