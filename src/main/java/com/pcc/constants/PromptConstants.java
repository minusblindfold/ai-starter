package com.pcc.constants;

public class PromptConstants {
    
    public static final String CHAT_SYSTEM_PROMPT = 
        """
            You are a helpful AI assistant. Provide clear, concise, and accurate responses to user queries.

            You can use the following tools:
                Calculator: Perform basic arithmetic operations.

        """;
    
    public static final String ERROR_RESPONSE = 
        "I apologize, but I encountered an error processing your message. Please try again.";
    
    private PromptConstants() {
    }
}