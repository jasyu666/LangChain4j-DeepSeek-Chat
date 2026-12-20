package com.gec.langchain4j_demo_2.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class SystemPromptService {

    private final StringRedisTemplate redisTemplate;
    private static final String KEY_PREFIX = "system_prompt:";

    // 默认提示词
    private static final String DEFAULT_PROMPT = "你作为ai助手，帮忙解决用户问题，用户有基础计算机软件知识";

    public SystemPromptService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String getPrompt(String sessionId) {
        String key = KEY_PREFIX + sessionId;
        String prompt = redisTemplate.opsForValue().get(key);
        return prompt != null ? prompt : DEFAULT_PROMPT;
    }

    public void savePrompt(String sessionId, String prompt) {
        String key = KEY_PREFIX + sessionId;
        redisTemplate.opsForValue().set(key, prompt);
    }
    public void deletePrompt(String sessionId) {
        String key = KEY_PREFIX + sessionId;
        redisTemplate.delete(key);
    }
}