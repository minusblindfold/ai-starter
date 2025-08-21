package com.pcc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_message", columnDefinition = "TEXT")
    private String userMessage;
    
    @Column(name = "ai_response", columnDefinition = "TEXT")
    private String aiResponse;
    
    @Column(name = "prompt_used", columnDefinition = "TEXT")
    private String promptUsed;
    
    @Column(name = "request_timestamp")
    private LocalDateTime requestTimestamp;
    
    @Column(name = "response_timestamp")
    private LocalDateTime responseTimestamp;
    
    @Column(name = "processing_time_ms")
    private Long processingTimeMs;
    
    @Column(name = "model_used")
    private String modelUsed;
    
    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "tokens_used")
    private Integer tokensUsed;
    
    @Column(name = "prompt_tokens")
    private Integer promptTokens;
    
    @Column(name = "completion_tokens")
    private Integer completionTokens;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @PrePersist
    protected void onCreate() {
        if (requestTimestamp == null) {
            requestTimestamp = LocalDateTime.now();
        }
    }
}