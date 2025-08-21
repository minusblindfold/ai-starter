package com.pcc.repository;

import com.pcc.entity.ChatLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatLogRepository extends JpaRepository<ChatLog, Long> {
    
    List<ChatLog> findBySessionIdOrderByRequestTimestampDesc(String sessionId);
    
    
    List<ChatLog> findByRequestTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT AVG(c.processingTimeMs) FROM ChatLog c WHERE c.requestTimestamp BETWEEN ?1 AND ?2")
    Double findAverageProcessingTime(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(c) FROM ChatLog c WHERE c.status = ?1 AND c.requestTimestamp BETWEEN ?2 AND ?3")
    Long countByStatusAndTimestampBetween(String status, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT SUM(c.tokensUsed) FROM ChatLog c WHERE c.requestTimestamp BETWEEN ?1 AND ?2")
    Long sumTotalTokensUsed(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT SUM(c.promptTokens) FROM ChatLog c WHERE c.requestTimestamp BETWEEN ?1 AND ?2")
    Long sumPromptTokensUsed(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT SUM(c.completionTokens) FROM ChatLog c WHERE c.requestTimestamp BETWEEN ?1 AND ?2")
    Long sumCompletionTokensUsed(LocalDateTime start, LocalDateTime end);
    
    List<ChatLog> findTop10ByOrderByRequestTimestampDesc();
}