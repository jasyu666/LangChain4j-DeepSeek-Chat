package com.gec.langchain4j_demo_2.service;

import com.gec.langchain4j_demo_2.dto.ChatMessageDTO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatHistoryService {
    private final StringRedisTemplate redisTemplate;
    private static final String HISTORY_KEY_PREFIX = "history:";
    public ChatHistoryService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    /**
     * 向历史记录追加一条消息
     */
    public void appendMessage(String sessionId, String type, String text) {
        String key = HISTORY_KEY_PREFIX + sessionId;
        // 格式: "TYPE|text内容"，用 | 分隔
        String value = type + "|" + text;
        redisTemplate.opsForList().rightPush(key, value);
    }
    /**
     * 获取完整历史（所有消息，不受窗口限制）
     */
    public List<ChatMessageDTO> getHistory(String sessionId) {
        String key = HISTORY_KEY_PREFIX + sessionId;
        List<String> rawList = redisTemplate.opsForList().range(key, 0, -1);
        if (rawList == null || rawList.isEmpty()) {
            return List.of();
        }
        List<ChatMessageDTO> result = new ArrayList<>();
        for (String raw : rawList) {
            int idx = raw.indexOf('|');
            if (idx > 0) {
                String type = raw.substring(0, idx);
                String text = raw.substring(idx + 1);
                result.add(new ChatMessageDTO(type, text));
            }
        }
        return result;
    }
    /**
     * 清空某个会话的历史
     */
    public void clearHistory(String sessionId) {
        redisTemplate.delete(HISTORY_KEY_PREFIX + sessionId);
    }
}
