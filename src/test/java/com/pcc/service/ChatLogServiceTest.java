package com.pcc.service;

import com.pcc.constants.StatusConstants;
import com.pcc.constants.TestConstants;
import com.pcc.entity.ChatLog;
import com.pcc.repository.ChatLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatLogServiceTest {

    @Mock
    private ChatLogRepository chatLogRepository;

    @InjectMocks
    private ChatLogService chatLogService;

    @Test
    void testStartChatLog() {
        String userMessage = TestConstants.TEST_USER_MESSAGE;
        String promptUsed = TestConstants.TEST_PROMPT;
        String sessionId = TestConstants.TEST_SESSION_ID;

        ChatLog savedChatLog = ChatLog.builder()
                .id(1L)
                .userMessage(userMessage)
                .promptUsed(promptUsed)
                .sessionId(sessionId)
                .status(StatusConstants.PROCESSING)
                .requestTimestamp(LocalDateTime.now())
                .build();

        when(chatLogRepository.save(any(ChatLog.class))).thenReturn(savedChatLog);

        ChatLog result = chatLogService.startChatLog(userMessage, promptUsed, sessionId);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(userMessage, result.getUserMessage());
        assertEquals(sessionId, result.getSessionId());
        assertEquals(StatusConstants.PROCESSING, result.getStatus());

        ArgumentCaptor<ChatLog> captor = ArgumentCaptor.forClass(ChatLog.class);
        verify(chatLogRepository).save(captor.capture());
        ChatLog capturedLog = captor.getValue();
        assertEquals(userMessage, capturedLog.getUserMessage());
        assertEquals(promptUsed, capturedLog.getPromptUsed());
        assertEquals(sessionId, capturedLog.getSessionId());
    }

    @Test
    void testCompleteChatLog() {
        Long chatLogId = 1L;
        String aiResponse = TestConstants.TEST_AI_RESPONSE;
        String modelUsed = TestConstants.TEST_MODEL_GPT4;
        Integer promptTokens = 10;
        Integer completionTokens = 20;
        Integer totalTokens = 30;

        ChatLog existingChatLog = ChatLog.builder()
                .id(chatLogId)
                .userMessage(TestConstants.TEST_USER_MESSAGE)
                .requestTimestamp(LocalDateTime.now().minusSeconds(5))
                .status(StatusConstants.PROCESSING)
                .build();

        when(chatLogRepository.findById(chatLogId)).thenReturn(Optional.of(existingChatLog));
        when(chatLogRepository.save(any(ChatLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChatLog result = chatLogService.completeChatLog(chatLogId, aiResponse, modelUsed, 
                promptTokens, completionTokens, totalTokens);

        assertNotNull(result);
        assertEquals(aiResponse, result.getAiResponse());
        assertEquals(modelUsed, result.getModelUsed());
        assertEquals(promptTokens, result.getPromptTokens());
        assertEquals(completionTokens, result.getCompletionTokens());
        assertEquals(totalTokens, result.getTokensUsed());
        assertEquals(StatusConstants.COMPLETED, result.getStatus());
        assertNotNull(result.getResponseTimestamp());
        assertNotNull(result.getProcessingTimeMs());
    }

    @Test
    void testFailChatLog() {
        Long chatLogId = 1L;
        String errorMessage = TestConstants.TEST_ERROR_MESSAGE;

        ChatLog existingChatLog = ChatLog.builder()
                .id(chatLogId)
                .userMessage(TestConstants.TEST_USER_MESSAGE)
                .requestTimestamp(LocalDateTime.now().minusSeconds(3))
                .status(StatusConstants.PROCESSING)
                .build();

        when(chatLogRepository.findById(chatLogId)).thenReturn(Optional.of(existingChatLog));
        when(chatLogRepository.save(any(ChatLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChatLog result = chatLogService.failChatLog(chatLogId, errorMessage);

        assertNotNull(result);
        assertEquals(StatusConstants.FAILED, result.getStatus());
        assertEquals(errorMessage, result.getErrorMessage());
        assertNotNull(result.getResponseTimestamp());
        assertNotNull(result.getProcessingTimeMs());
    }

    @Test
    void testGetSessionHistory() {
        String sessionId = TestConstants.TEST_SESSION_ID;
        List<ChatLog> expectedLogs = Arrays.asList(
                ChatLog.builder().id(1L).sessionId(sessionId).build(),
                ChatLog.builder().id(2L).sessionId(sessionId).build()
        );

        when(chatLogRepository.findBySessionIdOrderByRequestTimestampDesc(sessionId))
                .thenReturn(expectedLogs);

        List<ChatLog> result = chatLogService.getSessionHistory(sessionId);

        assertEquals(2, result.size());
        verify(chatLogRepository).findBySessionIdOrderByRequestTimestampDesc(sessionId);
    }

    @Test
    void testGetTotalTokensUsed() {
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();
        Long expectedSum = 1000L;

        when(chatLogRepository.sumTotalTokensUsed(start, end)).thenReturn(expectedSum);

        Long result = chatLogService.getTotalTokensUsed(start, end);

        assertEquals(expectedSum, result);
    }

    @Test
    void testGetTotalTokensUsed_NullSum() {
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();

        when(chatLogRepository.sumTotalTokensUsed(start, end)).thenReturn(null);

        Long result = chatLogService.getTotalTokensUsed(start, end);

        assertEquals(0L, result);
    }
}