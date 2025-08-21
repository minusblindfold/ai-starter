package com.pcc.service;

import com.pcc.constants.PromptConstants;
import com.pcc.constants.TestConstants;
import com.pcc.entity.ChatLog;
import com.pcc.tools.CalculatorTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AzureChatServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private CalculatorTools calculatorTools;

    @Mock
    private ChatLogService chatLogService;

    @Mock
    private ChatClient.ChatClientRequestSpec chatClientRequestSpec;

    @Mock
    private ChatClient.ChatClientRequestSpec chatClientPromptRequestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @InjectMocks
    private AzureChatService azureChatService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(azureChatService, "modelName", TestConstants.TEST_MODEL_NAME);
    }

    @Test
    void testSendMessage_Success() {
        String userMessage = TestConstants.HELLO_USER_MESSAGE;
        String sessionId = TestConstants.TEST_SESSION_ID;
        String expectedResponse = TestConstants.HELLO_AI_RESPONSE;
        
        ChatLog mockChatLog = ChatLog.builder()
                .id(1L)
                .userMessage(userMessage)
                .sessionId(sessionId)
                .build();
        
        ChatResponse mockChatResponse = mock(ChatResponse.class);
        Generation mockGeneration = mock(Generation.class);
        AssistantMessage mockAssistantMessage = mock(AssistantMessage.class);
        ChatResponseMetadata mockMetadata = mock(ChatResponseMetadata.class);
        Usage mockUsage = mock(Usage.class);
        
        when(chatLogService.startChatLog(anyString(), anyString(), eq(sessionId)))
                .thenReturn(mockChatLog);
        
        when(chatClient.prompt()).thenReturn(chatClientPromptRequestSpec);
        when(chatClientPromptRequestSpec.system(anyString())).thenReturn(chatClientPromptRequestSpec);
        when(chatClientPromptRequestSpec.user(anyString())).thenReturn(chatClientPromptRequestSpec);
        when(chatClientPromptRequestSpec.tools(any())).thenReturn(chatClientPromptRequestSpec);
        when(chatClientPromptRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.chatResponse()).thenReturn(mockChatResponse);
        
        when(mockChatResponse.getResult()).thenReturn(mockGeneration);
        when(mockGeneration.getOutput()).thenReturn(mockAssistantMessage);
        when(mockAssistantMessage.getText()).thenReturn(expectedResponse);
        when(mockChatResponse.getMetadata()).thenReturn(mockMetadata);
        when(mockMetadata.getUsage()).thenReturn(mockUsage);
        when(mockUsage.getPromptTokens()).thenReturn(10);
        when(mockUsage.getCompletionTokens()).thenReturn(20);
        when(mockUsage.getTotalTokens()).thenReturn(30);
        
        String response = azureChatService.sendMessage(userMessage, sessionId);
        
        assertEquals(expectedResponse, response);
        verify(chatLogService).startChatLog(eq(userMessage), anyString(), eq(sessionId));
        verify(chatLogService).completeChatLog(eq(1L), eq(expectedResponse), eq(TestConstants.TEST_MODEL_NAME), eq(10), eq(20), eq(30));
    }

    @Test
    void testSendMessage_Error() {
        String userMessage = TestConstants.HELLO_USER_MESSAGE;
        String sessionId = TestConstants.TEST_SESSION_ID;
        
        ChatLog mockChatLog = ChatLog.builder()
                .id(1L)
                .userMessage(userMessage)
                .sessionId(sessionId)
                .build();
        
        when(chatLogService.startChatLog(anyString(), anyString(), eq(sessionId)))
                .thenReturn(mockChatLog);
        
        when(chatClient.prompt()).thenThrow(new RuntimeException(TestConstants.TEST_API_ERROR));
        
        String response = azureChatService.sendMessage(userMessage, sessionId);
        
        assertEquals(PromptConstants.ERROR_RESPONSE, response);
        verify(chatLogService).failChatLog(eq(1L), eq(TestConstants.TEST_API_ERROR));
    }
}