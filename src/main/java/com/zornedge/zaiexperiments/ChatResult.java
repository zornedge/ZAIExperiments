package com.zornedge.zaiexperiments;

public class ChatResult {
    private final String rawJson;
    private final String content;

    public ChatResult(String rawJson, String content) {
        this.rawJson = rawJson;
        this.content = content;
    }

    public String getRawJson() {
        return rawJson;
    }

    public String getContent() {
        return content;
    }
}
