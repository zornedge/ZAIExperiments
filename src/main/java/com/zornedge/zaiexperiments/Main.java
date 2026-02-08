package com.zornedge.zaiexperiments;

public class Main {
    public static void main(String[] args) throws Exception {
        String baseUrl = "http://localhost:5000";
        String modelName = "whatever";

        // 2) Custom config for this particular test run
        GenerationConfig runConfig = GenerationConfig.builder()
                .temperature(0.7)
                .topP(0.92)
                .topK(60)
                .repetitionPenalty(1.05)
                .maxTokens(400)
                .build();

        LLMClient client = new OobaboogaClient(baseUrl, runConfig);

        String prompt = "Hi - this is Jason -- I'm testing an AI interface. Can you identify yourself (model name and what you can do)?";
        // ChatResult result = client.chatFull(prompt);

        // System.out.println("RAW JSON:\n" + result.getRawJson());
        // System.out.println("\nPARSED CONTENT:\n" + result.getContent());
    }
}