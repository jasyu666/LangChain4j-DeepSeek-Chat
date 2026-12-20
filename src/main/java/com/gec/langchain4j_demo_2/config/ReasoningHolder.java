package com.gec.langchain4j_demo_2.config;

public class ReasoningHolder {
    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    public static void set(String reasoning) {
        HOLDER.set(reasoning);
    }

    public static String get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}