package com.gec.langchain4j_demo_2.dto;

public class ChatMessageDTO {
    private String type;   // "USER" 或 "AI"
    private String text;   // 消息文本
    public ChatMessageDTO() {}
    public ChatMessageDTO(String type, String text) {
        this.type = type;
        this.text = text;
    }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}