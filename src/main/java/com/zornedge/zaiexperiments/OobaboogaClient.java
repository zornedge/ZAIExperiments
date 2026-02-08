package com.zornedge.zaiexperiments;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class OobaboogaClient implements LLMClient {

    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private final URI endpoint;
    private final GenerationConfig defaultConfig;

    public OobaboogaClient(String baseUrl, GenerationConfig defaultConfig) {
        this.httpClient = HttpClient.newHttpClient();
        this.mapper = new ObjectMapper();
        this.endpoint = URI.create(baseUrl); // e.g. "http://localhost:5000/v1/chat/completions"
        this.defaultConfig = defaultConfig;
    }

    @Override
    public ChatResponse chat(List<Message> messages) throws IOException {
        return chat(messages, defaultConfig);
    }

    @Override
    public ChatResponse chat(List<Message> messages, GenerationConfig config) throws IOException {
        ChatFullResponse full = chatFull(messages, config);
        return new ChatResponse(full.text());
    }

    @Override
    public ChatFullResponse chatFull(List<Message> messages, GenerationConfig config) throws IOException {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("mode", "chat");
            body.put("messages", toOobaboogaMessages(messages));

            // Add generation params from config
            body.putAll(config.toOobaboogaParams());

            String requestJson = mapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder(endpoint)
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .header("Content-Type", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            String responseJson = response.body();

            // TODO: adjust parsing to your actual endpoint shape
            String text = parseTextFromResponse(responseJson);

            return new ChatFullResponse(text, requestJson, responseJson);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while calling oobabooga", e);
        }
    }

    private List<Map<String, String>> toOobaboogaMessages(List<Message> messages) {
        List<Map<String, String>> list = new ArrayList<>();
        for (Message m : messages) {
            Map<String, String> entry = new HashMap<>();
            entry.put("role", m.role());
            entry.put("content", m.content());
            list.add(entry);
        }
        return list;
    }

    private String parseTextFromResponse(String responseJson) throws IOException {
        // Example shape, adapt to your actual API:
        // { "choices": [ { "message": { "content": "..." } } ] }
        var root = mapper.readTree(responseJson);
        return root
                .path("choices")
                .path(0)
                .path("message")
                .path("content")
                .asText();
    }
}

