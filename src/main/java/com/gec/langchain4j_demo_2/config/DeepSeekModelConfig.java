package com.gec.langchain4j_demo_2.config;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatRequestParameters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Configuration
public class DeepSeekModelConfig {   // 注意类名保持 DeepSeekModelConfig

    private final DeepSeekModelProperties props;

    public DeepSeekModelConfig(DeepSeekModelProperties props) {
        this.props = props;
    }

    @Bean
    public OpenAiChatModel deepSeekChatModel() {   // 方法名是 deepSeekChatModel，Bean 名就是 deepSeekChatModel
        return OpenAiChatModel.builder()
                .apiKey(props.getApiKey())
                .baseUrl(props.getBaseUrl())
                .modelName(props.getModelName())
                .temperature(props.getTemperature())
                .maxTokens(props.getMaxTokens())
                .logRequests(props.isLogRequests())
                .logResponses(props.isLogResponses())
                .timeout(Duration.ofSeconds(120))
                .returnThinking(props.isReturnThinking())
                .defaultRequestParameters(OpenAiChatRequestParameters.builder()
                        .reasoningEffort(props.getReasoningEffort())
                        .customParameters(Map.of(
                                "thinking", Map.of(
                                        "type", props.isThinkingEnabled() ? "enabled" : "disabled"
                                )
                        ))
                        .build()
                )
                .listeners(List.of(new ReasoningCaptureListener()))
                .build();
    }
}