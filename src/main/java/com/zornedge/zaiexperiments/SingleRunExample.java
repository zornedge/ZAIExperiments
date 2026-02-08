package com.zornedge.zaiexperiments;

import java.nio.file.Path;
import java.util.List;

public class SingleRunExample {

    public static void main(String[] args) throws Exception {
        // 1) Build client with default config
        GenerationConfig defaultConfig = GenerationConfig.builder()
                .temperature(0.8)
                .topP(0.9)
                .topK(40)
                .repetitionPenalty(1.08)
                .maxTokens(512)
                .build();

        LLMClient client = new OobaboogaClient(
                "http://localhost:5000/v1/chat/completions",
                defaultConfig
        );

        // 2) Custom config for this particular test run
        GenerationConfig runConfig = GenerationConfig.builder()
                .temperature(1.3)       // more wild ideas
                .topP(0.95)
                .topK(80)
                .repetitionPenalty(1.05) // mild, keeps it from looping
                .maxTokens(400)
                .build();

        // 3) Messages (system + user)
        List<Message> messages = List.of(
                Message.system(
                        "You are a slapstick comedy story engine. " +
                                "ALWAYS respond with a short, funny story scene, never with explanations, advice, " +
                                "or real-world animal behavior. " +
                                "Everything is cartoon logic, and nobody is harmed in a realistic way. " +
                                "Write in tight, vivid paragraphs. All characters are adults (18+)."
                ),
                Message.user(
                        "In a cartoon world, a chicken named Nugget peacefully eats a fried egg, " +
                                "then suddenly realizes it was technically egg cannibalism. " +
                                "Write what happens next as a silly slapstick scene: how does Nugget freak out, " +
                                "how do the other barn animals react, and what ridiculous thing happens at the end?"
                )
        );

        // 4) Call model and capture raw JSON for logging
        ChatFullResponse resp = null;
        try {
            resp = client.chatFull(messages, runConfig);
        } catch (Exception ex) {
            System.out.println("There seems to have been an issue with connecting... please check.");
            ex.printStackTrace();
            System.exit(-1);
        }

        String modelName = "huihui-ai_Mistral-Small-24B-Instruct-2501-abliterated-Q5_K_M"; // or whatever you’re testing
        String combinedInput = messages.toString(); // or just the user content if you prefer

        // 5) Log to Excel (if possible) and HTML (always)
        try (ExcelExperimentLogger excelLogger = new ExcelExperimentLogger(Path.of("llm_experiments.xlsx"))) {
            excelLogger.logRow(
                    modelName,
                    runConfig,
                    combinedInput,
                    resp.text(),
                    resp.rawRequestJson(),
                    resp.rawResponseJson()
            );
            System.out.println("✓ Results logged to Excel");
        } catch (java.nio.file.FileSystemException fse) {
            System.err.println("⚠ Excel file is locked - skipping Excel logging");
        }

        // HTML always succeeds (separate try block)
        try (HtmlExperimentLogger htmlLogger = new HtmlExperimentLogger(Path.of("experiments.html"))) {
            htmlLogger.logRow(
                    modelName,
                    runConfig,
                    combinedInput,
                    resp.text(),
                    resp.rawRequestJson(),
                    resp.rawResponseJson()
            );
            System.out.println("✓ Results logged to HTML");
        }

        System.out.println("\nRun complete. Output:\n\n" + resp.text());

        System.out.println("Run complete. Output:\n\n" + resp.text());
    }
}
