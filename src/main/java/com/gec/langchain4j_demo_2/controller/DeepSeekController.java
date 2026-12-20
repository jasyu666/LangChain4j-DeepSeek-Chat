package com.gec.langchain4j_demo_2.controller;

import com.gec.langchain4j_demo_2.config.ReasoningHolder;
import com.gec.langchain4j_demo_2.dto.AskRequest;
import com.gec.langchain4j_demo_2.dto.AskResponse;
import com.gec.langchain4j_demo_2.dto.ChatMessageDTO;
import com.gec.langchain4j_demo_2.service.ChatHistoryService;
import com.gec.langchain4j_demo_2.service.DeepSeekAssistant;
import com.gec.langchain4j_demo_2.service.SystemPromptService;
import com.gec.langchain4j_demo_2.store.RedisChatMemoryStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class DeepSeekController {
    private static final Logger log = LoggerFactory.getLogger(DeepSeekController.class);
    private final DeepSeekAssistant assistant;
    private final ChatHistoryService historyService;
    private final SystemPromptService systemPromptService;   // ← 添加字段
    private final RedisChatMemoryStore redisStore;
    // 构造函数注入
    public DeepSeekController(DeepSeekAssistant assistant,
                              ChatHistoryService historyService,
                              SystemPromptService systemPromptService,
                              RedisChatMemoryStore redisStore) {
        this.assistant = assistant;
        this.historyService = historyService;
        this.systemPromptService = systemPromptService;
        this.redisStore = redisStore;// ← 赋值
    }
    @PostMapping("/ask")
    public AskResponse ask(@RequestBody AskRequest request) {
        String systemPrompt = systemPromptService.getPrompt(request.getSessionId());
        if (systemPrompt == null) {
            systemPrompt = "你作为ai助手，帮忙解决用户问题，用户有基础计算机软件知识";
        }
        historyService.appendMessage(request.getSessionId(), "USER", request.getQuestion());
        String answer = assistant.chat(request.getSessionId(), request.getQuestion(), systemPrompt);
        String reasoning = ReasoningHolder.get();
        ReasoningHolder.clear();
        if (reasoning != null && !reasoning.isEmpty()) {
            historyService.appendMessage(request.getSessionId(), "REASONING", reasoning);
        }
        historyService.appendMessage(request.getSessionId(), "AI", answer);
        return new AskResponse(answer, reasoning);
    }
    @GetMapping("/history")
    public List<ChatMessageDTO> history(@RequestParam String sessionId) {
        return historyService.getHistory(sessionId);
    }
    @PostMapping("/system-prompt")
    public void setSystemPrompt(@RequestBody Map<String, String> body) {
        String sessionId = body.get("sessionId");
        String prompt = body.get("prompt");
        systemPromptService.savePrompt(sessionId, prompt);
    }
    @GetMapping("/system-prompt")
    public String getSystemPrompt(@RequestParam String sessionId) {
        return systemPromptService.getPrompt(sessionId);
    }
    @DeleteMapping("/session")
    public void clearSession(@RequestParam String sessionId) {
        // 1. 清除聊天记忆（ChatMemoryStore）
        redisStore.deleteMessages(sessionId);

        // 2. 清除完整历史记录（ChatHistoryService）
        historyService.clearHistory(sessionId);

        // 3. 清除自定义提示词（如果有）
        systemPromptService.deletePrompt(sessionId);  // SystemPromptService 需新增 delete 方法

        log.info("Session {} cleared", sessionId);
    }
}