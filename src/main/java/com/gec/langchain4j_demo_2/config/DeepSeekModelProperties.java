package com.gec.langchain4j_demo_2.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "langchain4j.open-ai.chat-model")
public class DeepSeekModelProperties {
    private String apiKey;
    private String baseUrl;
    private String modelName;
    private double temperature = 0.7;
    private int maxTokens = 10240;
    private boolean logRequests = true;
    private boolean logResponses = true;
    private String reasoningEffort;
    private boolean thinkingEnabled = true;
    private boolean returnThinking = true;

    // ----- 以下是自动生成的标准 getter/setter -----
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public int getMaxTokens() { return maxTokens; }
    public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }
    public boolean isLogRequests() { return logRequests; }
    public void setLogRequests(boolean logRequests) { this.logRequests = logRequests; }
    public boolean isLogResponses() { return logResponses; }
    public void setLogResponses(boolean logResponses) { this.logResponses = logResponses; }
    public String getReasoningEffort() { return reasoningEffort; }
    public void setReasoningEffort(String reasoningEffort) { this.reasoningEffort = reasoningEffort; }
    public boolean isThinkingEnabled() { return thinkingEnabled; }
    public void setThinkingEnabled(boolean thinkingEnabled) { this.thinkingEnabled = thinkingEnabled; }
    public boolean isReturnThinking() { return returnThinking; }
    public void setReturnThinking(boolean returnThinking) { this.returnThinking = returnThinking; }
}