package com.zornedge.zaiexperiments;

import java.nio.file.Path;
import java.util.List;

public class ParameterSweepRunner {

    public static void main(String[] args) throws Exception {

        // ========== CONFIGURATION ==========

        String baseUrl = "http://localhost:5000/v1/chat/completions";
        String modelName = "huihui-ai_Mistral-Small-24B-Instruct-2501-abliterated-Q5_K_M";

        // Parameter ranges to test (customize these)
        double[] topPs = {0.90, 0.95, 0.98};
        int[] topKs = {40, 60, 80};
        double[] temperatures = {0.7, 0.9, 1.1};

        // Fixed parameters
        double repetitionPenalty = 1.05;
        int maxTokens = 400;

        // Test prompt (same for all experiments)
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

        // ========== EXECUTION ==========

        int totalExperiments = topPs.length * topKs.length * temperatures.length;
        int currentExperiment = 0;

        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║         LLM PARAMETER SWEEP EXPERIMENT                         ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Model: " + modelName);
        System.out.println("Total experiments: " + totalExperiments);
        System.out.println("Order: Top-P → Top-K → Temperature");
        System.out.println("Fixed: rep_penalty=" + repetitionPenalty + ", max_tokens=" + maxTokens);
        System.out.println();
        System.out.println("Starting sweep...");
        System.out.println("────────────────────────────────────────────────────────────────");
        System.out.println();

        // Create a single default config client (unused, just for interface)
        GenerationConfig defaultConfig = GenerationConfig.builder().build();
        LLMClient client = new OobaboogaClient(baseUrl, defaultConfig);

        // Sweep order: Top-P → Top-K → Temperature
        for (double topP : topPs) {
            for (int topK : topKs) {
                for (double temperature : temperatures) {

                    currentExperiment++;

                    // Build config for this experiment
                    GenerationConfig config = GenerationConfig.builder()
                            .topP(topP)
                            .topK(topK)
                            .temperature(temperature)
                            .repetitionPenalty(repetitionPenalty)
                            .maxTokens(maxTokens)
                            .build();

                    // Print progress
                    System.out.printf("[%3d/%3d] Testing: top_p=%.2f, top_k=%3d, temp=%.2f ... ",
                            currentExperiment, totalExperiments, topP, topK, temperature);
                    System.out.flush();

                    // Call model
                    ChatFullResponse resp = null;
                    try {
                        resp = client.chatFull(messages, config);
                        System.out.println("✓ SUCCESS");
                    } catch (Exception ex) {
                        System.out.println("✗ FAILED");
                        System.err.println("    Error: " + ex.getMessage());
                        continue; // Skip logging on failure
                    }

                    // Log to Excel (fails gracefully if locked)
                    try (ExcelExperimentLogger logger = new ExcelExperimentLogger(Path.of("llm_experiments.xlsx"))) {
                        String combinedInput = messages.toString();
                        logger.logRow(
                                modelName,
                                config,
                                combinedInput,
                                resp.text(),
                                resp.rawRequestJson(),
                                resp.rawResponseJson()
                        );
                    } catch (java.nio.file.FileSystemException fse) {
                        System.err.println("    ⚠ Excel file locked - results not logged!");
                    }

                    // Optional: small delay to avoid hammering the API
                    Thread.sleep(500);
                }
            }
        }

        System.out.println();
        System.out.println("────────────────────────────────────────────────────────────────");
        System.out.println("✓ Sweep complete! Check llm_experiments.xlsx for results.");
        System.out.println();
        System.out.println("Analysis tips:");
        System.out.println("  • Sort by Top-P to see effect of nucleus sampling");
        System.out.println("  • Sort by Top-K to see effect of token limiting");
        System.out.println("  • Sort by Temperature to see creativity vs coherence");
        System.out.println("  • Read Output column to judge quality");
    }
}