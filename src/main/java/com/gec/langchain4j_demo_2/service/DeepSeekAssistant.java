package com.gec.langchain4j_demo_2.service;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "deepSeekChatModel",
        chatMemoryProvider = "chatMemoryProvider"    // ← 加上这一行
)
public interface DeepSeekAssistant {
    @SystemMessage("{{systemPrompt}}")
    String chat(@MemoryId String sessionId, @UserMessage String userMessage, @V("systemPrompt") String systemPrompt);
}