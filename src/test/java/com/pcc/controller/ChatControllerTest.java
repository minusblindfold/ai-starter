package com.pcc.controller;

import com.pcc.constants.TestConstants;
import com.pcc.constants.WebConstants;
import com.pcc.service.AzureChatService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private AzureChatService azureChatService;

    @Mock
    private Model model;

    @Mock
    private HttpSession session;

    @InjectMocks
    private ChatController chatController;

    @Test
    void testChatPage_NewSession() {
        when(session.getAttribute(WebConstants.SESSION_ID_ATTRIBUTE)).thenReturn(null);
        when(session.getId()).thenReturn(TestConstants.NEW_SESSION_ID);

        String viewName = chatController.chatPage(model, session);

        assertEquals(WebConstants.CHAT_VIEW, viewName);
        verify(session).setAttribute(WebConstants.SESSION_ID_ATTRIBUTE, TestConstants.NEW_SESSION_ID);
        verify(model).addAttribute(WebConstants.WELCOME_MESSAGE_ATTRIBUTE, WebConstants.WELCOME_MESSAGE);
    }

    @Test
    void testChatPage_ExistingSession() {
        when(session.getAttribute(WebConstants.SESSION_ID_ATTRIBUTE)).thenReturn(TestConstants.EXISTING_SESSION_ID);

        String viewName = chatController.chatPage(model, session);

        assertEquals(WebConstants.CHAT_VIEW, viewName);
        verify(session, never()).setAttribute(anyString(), anyString());
        verify(model).addAttribute(WebConstants.WELCOME_MESSAGE_ATTRIBUTE, WebConstants.WELCOME_MESSAGE);
    }

    @Test
    void testSendMessage_WithExistingSession() {
        String userMessage = TestConstants.TEST_USER_MESSAGE;
        String sessionId = TestConstants.TEST_SESSION_ID_789;
        String expectedResponse = TestConstants.TEST_AI_RESPONSE;

        when(session.getAttribute(WebConstants.SESSION_ID_ATTRIBUTE)).thenReturn(sessionId);
        when(azureChatService.sendMessage(userMessage, sessionId)).thenReturn(expectedResponse);

        String response = chatController.sendMessage(userMessage, session);

        assertEquals(expectedResponse, response);
        verify(azureChatService).sendMessage(userMessage, sessionId);
        verify(session, never()).setAttribute(anyString(), anyString());
    }

    @Test
    void testSendMessage_WithoutSession() {
        String userMessage = TestConstants.TEST_USER_MESSAGE;
        String newSessionId = TestConstants.NEW_SESSION_ID_999;
        String expectedResponse = TestConstants.TEST_AI_RESPONSE;

        when(session.getAttribute(WebConstants.SESSION_ID_ATTRIBUTE)).thenReturn(null);
        when(session.getId()).thenReturn(newSessionId);
        when(azureChatService.sendMessage(userMessage, newSessionId)).thenReturn(expectedResponse);

        String response = chatController.sendMessage(userMessage, session);

        assertEquals(expectedResponse, response);
        verify(session).setAttribute(WebConstants.SESSION_ID_ATTRIBUTE, newSessionId);
        verify(azureChatService).sendMessage(userMessage, newSessionId);
    }
}