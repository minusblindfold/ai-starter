package com.pcc.service;

import com.pcc.constants.StatusConstants;
import com.pcc.entity.ChatLog;
import com.pcc.repository.ChatLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatLogService {
    
    private final ChatLogRepository chatLogRepository;
    
    @Transactional
    public ChatLog startChatLog(String userMessage, String promptUsed, String sessionId) {
        ChatLog chatLog = ChatLog.builder()
                .userMessage(userMessage)
                .promptUsed(promptUsed)
                .requestTimestamp(LocalDateTime.now())
                .sessionId(sessionId != null ? sessionId : generateSessionId())
                .status(StatusConstants.PROCESSING)
                .build();
        
        return chatLogRepository.save(chatLog);
    }
    
    @Transactional
    public ChatLog completeChatLog(Long chatLogId, String aiResponse, String modelUsed, Integer tokensUsed) {
        ChatLog chatLog = chatLogRepository.findById(chatLogId)
                .orElseThrow(() -> new RuntimeException("ChatLog not found with id: " + chatLogId));
        
        LocalDateTime responseTime = LocalDateTime.now();
        long processingTime = ChronoUnit.MILLIS.between(chatLog.getRequestTimestamp(), responseTime);
        
        chatLog.setAiResponse(aiResponse);
        chatLog.setResponseTimestamp(responseTime);
        chatLog.setProcessingTimeMs(processingTime);
        chatLog.setModelUsed(modelUsed);
        chatLog.setTokensUsed(tokensUsed);
        chatLog.setStatus(StatusConstants.COMPLETED);

        return chatLogRepository.save(chatLog);
    }
    
    @Transactional
    public ChatLog completeChatLog(Long chatLogId, String aiResponse, String modelUsed, 
                                  Integer promptTokens, Integer completionTokens, Integer totalTokens) {
        ChatLog chatLog = chatLogRepository.findById(chatLogId)
                .orElseThrow(() -> new RuntimeException("ChatLog not found with id: " + chatLogId));
        
        LocalDateTime responseTime = LocalDateTime.now();
        long processingTime = ChronoUnit.MILLIS.between(chatLog.getRequestTimestamp(), responseTime);
        
        chatLog.setAiResponse(aiResponse);
        chatLog.setResponseTimestamp(responseTime);
        chatLog.setProcessingTimeMs(processingTime);
        chatLog.setModelUsed(modelUsed);
        chatLog.setPromptTokens(promptTokens);
        chatLog.setCompletionTokens(completionTokens);
        chatLog.setTokensUsed(totalTokens);
        chatLog.setStatus(StatusConstants.COMPLETED);

        return chatLogRepository.save(chatLog);
    }
    
    @Transactional
    public ChatLog failChatLog(Long chatLogId, String errorMessage) {
        ChatLog chatLog = chatLogRepository.findById(chatLogId)
                .orElseThrow(() -> new RuntimeException("ChatLog not found with id: " + chatLogId));
        
        LocalDateTime responseTime = LocalDateTime.now();
        long processingTime = ChronoUnit.MILLIS.between(chatLog.getRequestTimestamp(), responseTime);
        
        chatLog.setResponseTimestamp(responseTime);
        chatLog.setProcessingTimeMs(processingTime);
        chatLog.setStatus(StatusConstants.FAILED);
        chatLog.setErrorMessage(errorMessage);
        
        return chatLogRepository.save(chatLog);
    }
    
    public List<ChatLog> getSessionHistory(String sessionId) {
        return chatLogRepository.findBySessionIdOrderByRequestTimestampDesc(sessionId);
    }
    
    
    public List<ChatLog> getRecentChats() {
        return chatLogRepository.findTop10ByOrderByRequestTimestampDesc();
    }
    
    public Double getAverageProcessingTime(LocalDateTime start, LocalDateTime end) {
        return chatLogRepository.findAverageProcessingTime(start, end);
    }
    
    public Long getSuccessCount(LocalDateTime start, LocalDateTime end) {
        return chatLogRepository.countByStatusAndTimestampBetween(StatusConstants.COMPLETED, start, end);
    }
    
    public Long getFailureCount(LocalDateTime start, LocalDateTime end) {
        return chatLogRepository.countByStatusAndTimestampBetween(StatusConstants.FAILED, start, end);
    }
    
    public Long getTotalTokensUsed(LocalDateTime start, LocalDateTime end) {
        Long sum = chatLogRepository.sumTotalTokensUsed(start, end);
        return sum != null ? sum : 0L;
    }
    
    public Long getPromptTokensUsed(LocalDateTime start, LocalDateTime end) {
        Long sum = chatLogRepository.sumPromptTokensUsed(start, end);
        return sum != null ? sum : 0L;
    }
    
    public Long getCompletionTokensUsed(LocalDateTime start, LocalDateTime end) {
        Long sum = chatLogRepository.sumCompletionTokensUsed(start, end);
        return sum != null ? sum : 0L;
    }
    
    private String generateSessionId() {
        return UUID.randomUUID().toString();
    }
}