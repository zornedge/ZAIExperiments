package com.zornedge.zaiexperiments;

import java.io.IOException;
import java.util.List;

public interface LLMClient {

    // Simple, uses default config
    ChatResponse chat(List<Message> messages) throws IOException;

    // Simple, but with explicit config for experiments
    ChatResponse chat(List<Message> messages, GenerationConfig config) throws IOException;

    // Full, returns parsed + raw JSON (for logging)
    ChatFullResponse chatFull(List<Message> messages, GenerationConfig config) throws IOException;
}
