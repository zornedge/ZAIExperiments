package com.zornedge.zaiexperiments;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public final class CsvExperimentLogger implements Closeable {

    private final Path path;
    private final BufferedWriter writer;
    private boolean headerWritten;

    public CsvExperimentLogger(Path path) throws IOException {
        this.path = path;
        boolean newFile = Files.notExists(path);
        this.writer = Files.newBufferedWriter(path,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND);
        this.headerWritten = !newFile;

        if (newFile) {
            writeHeader();
        }
    }

    private void writeHeader() throws IOException {
        String header = String.join(",",
                "timestamp",
                "model",
                "temperature",
                "top_p",
                "top_k",
                "repetition_penalty",
                "max_tokens",
                "input",
                "output",
                "json_input",
                "json_output"
        );
        writer.write(header);
        writer.newLine();
        headerWritten = true;
        writer.flush();
    }

    private static String csvEscape(String value) {
        if (value == null) return "";
        // Escape double quotes by doubling them
        String escaped = value.replace("\"", "\"\"");
        // Wrap in quotes to be safe with commas/newlines
        return "\"" + escaped + "\"";
    }

    public void logRow(
            String model,
            GenerationConfig config,
            String inputText,
            String outputText,
            String jsonInput,
            String jsonOutput
    ) throws IOException {

        String line = String.join(",",
                csvEscape(Instant.now().toString()),
                csvEscape(model),
                csvEscape(String.valueOf(config.temperature())),
                csvEscape(String.valueOf(config.topP())),
                csvEscape(String.valueOf(config.topK())),
                csvEscape(String.valueOf(config.repetitionPenalty())),
                csvEscape(String.valueOf(config.maxTokens())),
                csvEscape(inputText),
                csvEscape(outputText),
                csvEscape(jsonInput),
                csvEscape(jsonOutput)
        );

        writer.write(line);
        writer.newLine();
        writer.flush();
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }
}
