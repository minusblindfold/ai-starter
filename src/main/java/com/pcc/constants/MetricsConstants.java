package com.pcc.constants;

public class MetricsConstants {
    
    public static final String AVERAGE_PROCESSING_TIME_KEY = "averageProcessingTimeMs";
    public static final String SUCCESS_COUNT_KEY = "successCount";
    public static final String FAILURE_COUNT_KEY = "failureCount";
    public static final String TOTAL_REQUESTS_KEY = "totalRequests";
    public static final String SUCCESS_RATE_KEY = "successRate";
    public static final String TOKEN_USAGE_KEY = "tokenUsage";
    public static final String TOTAL_TOKENS_KEY = "totalTokens";
    public static final String PROMPT_TOKENS_KEY = "promptTokens";
    public static final String COMPLETION_TOKENS_KEY = "completionTokens";
    
    public static final String SUCCESS_RATE_FORMAT = "%.2f%%";
    
    private MetricsConstants() {
    }
}