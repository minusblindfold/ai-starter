package com.pcc.controller;

import com.pcc.constants.MetricsConstants;
import com.pcc.entity.ChatLog;
import com.pcc.service.ChatLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat-metrics")
@RequiredArgsConstructor
public class ChatMetricsController {
    
    private final ChatLogService chatLogService;
    
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<ChatLog>> getSessionHistory(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatLogService.getSessionHistory(sessionId));
    }
    
    
    @GetMapping("/recent")
    public ResponseEntity<List<ChatLog>> getRecentChats() {
        return ResponseEntity.ok(chatLogService.getRecentChats());
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        
        Map<String, Object> stats = new HashMap<>();
        stats.put(MetricsConstants.AVERAGE_PROCESSING_TIME_KEY, chatLogService.getAverageProcessingTime(start, end));
        stats.put(MetricsConstants.SUCCESS_COUNT_KEY, chatLogService.getSuccessCount(start, end));
        stats.put(MetricsConstants.FAILURE_COUNT_KEY, chatLogService.getFailureCount(start, end));
        
        long total = (Long) stats.get(MetricsConstants.SUCCESS_COUNT_KEY) + (Long) stats.get(MetricsConstants.FAILURE_COUNT_KEY);
        stats.put(MetricsConstants.TOTAL_REQUESTS_KEY, total);
        
        if (total > 0) {
            double successRate = ((Long) stats.get(MetricsConstants.SUCCESS_COUNT_KEY) * 100.0) / total;
            stats.put(MetricsConstants.SUCCESS_RATE_KEY, String.format(MetricsConstants.SUCCESS_RATE_FORMAT, successRate));
        }
        
        Map<String, Object> tokenStats = new HashMap<>();
        tokenStats.put(MetricsConstants.TOTAL_TOKENS_KEY, chatLogService.getTotalTokensUsed(start, end));
        tokenStats.put(MetricsConstants.PROMPT_TOKENS_KEY, chatLogService.getPromptTokensUsed(start, end));
        tokenStats.put(MetricsConstants.COMPLETION_TOKENS_KEY, chatLogService.getCompletionTokensUsed(start, end));
        stats.put(MetricsConstants.TOKEN_USAGE_KEY, tokenStats);
        
        return ResponseEntity.ok(stats);
    }
}