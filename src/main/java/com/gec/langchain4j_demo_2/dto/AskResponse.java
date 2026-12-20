package com.gec.langchain4j_demo_2.dto;

public class AskResponse {
    private String answer;
    private String reasoning;

    public AskResponse() {}

    public AskResponse(String answer, String reasoning) {
        this.answer = answer;
        this.reasoning = reasoning;
    }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }
}