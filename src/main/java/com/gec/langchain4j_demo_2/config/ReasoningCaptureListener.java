package com.gec.langchain4j_demo_2.config;

import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReasoningCaptureListener implements ChatModelListener {

    private static final Logger log = LoggerFactory.getLogger(ReasoningCaptureListener.class);

    @Override
    public void onRequest(ChatModelRequestContext context) {
        ReasoningHolder.clear();
    }

    @Override
    public void onResponse(ChatModelResponseContext context) {
        if (context.chatResponse() != null && context.chatResponse().aiMessage() != null) {
            // ⚠️ 正确的方法名是 thinking()，不是 reasoningContent()
            String reasoning = context.chatResponse().aiMessage().thinking();
            if (reasoning != null && !reasoning.isEmpty()) {
                ReasoningHolder.set(reasoning);
                log.debug("Captured reasoning content: {} chars", reasoning.length());
            }
        }
    }

    @Override
    public void onError(ChatModelErrorContext context) {
        ReasoningHolder.clear();
    }
}