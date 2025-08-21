package com.pcc.service;

import com.pcc.constants.PromptConstants;
import com.pcc.entity.ChatLog;
import com.pcc.tools.CalculatorTools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AzureChatService {

    private final ChatClient chatClient;
    private final CalculatorTools calculatorTools;
    private final ChatLogService chatLogService;
    private final VectorStoreService vectorStoreService;

    
    @Value("${spring.ai.azure.openai.chat.options.model:gpt-4.1}")
    private String modelName;

    public String sendMessage(String userMessage, String sessionId) {
        ChatLog chatLog = null;
        
        try {
            log.info("Received user message: {}", userMessage);
            
            chatLog = chatLogService.startChatLog(
                userMessage, 
                PromptConstants.CHAT_SYSTEM_PROMPT, 
                sessionId
            );
            
            ChatResponse chatResponse = chatClient.prompt()
                .system(PromptConstants.CHAT_SYSTEM_PROMPT)
                .user(userMessage)
                .advisors(vectorStoreService.getVectorStore())
                .tools(calculatorTools)
                .call()
                .chatResponse();


            assert chatResponse != null;
            String response = chatResponse.getResult().getOutput().getText();
            
            Integer promptTokens = null;
            Integer completionTokens = null;
            Integer totalTokens = null;

            if (chatResponse.getMetadata().getUsage() != null) {
                Usage usage = chatResponse.getMetadata().getUsage();
                promptTokens = usage.getPromptTokens() != null ? Math.toIntExact(usage.getPromptTokens()) : null;
                completionTokens = usage.getCompletionTokens() != null ? Math.toIntExact(usage.getCompletionTokens()) : null;
                totalTokens = usage.getTotalTokens() != null ? Math.toIntExact(usage.getTotalTokens()) : null;
                
                log.info("Token usage - Prompt: {}, Completion: {}, Total: {}", 
                    promptTokens, completionTokens, totalTokens);
            }
            
            log.info("Assistant response: {}", response);
            
            chatLogService.completeChatLog(
                chatLog.getId(),
                response,
                modelName,
                promptTokens,
                completionTokens,
                totalTokens
            );
            
            return response;
            
        } catch (Exception e) {
            log.error("Error processing chat message", e);
            
            if (chatLog != null) {
                chatLogService.failChatLog(chatLog.getId(), e.getMessage());
            }
            
            return PromptConstants.ERROR_RESPONSE;
        }
    }
}