package com.zornedge.zaiexperiments;

import java.util.HashMap;
import java.util.Map;

public final class GenerationConfig {

    private final Double temperature;
    private final Double topP;
    private final Integer topK;
    private final Double repetitionPenalty;
    private final Integer maxTokens;
    private final Long seed;
    private final String[] stopSequences;

    private GenerationConfig(Builder b) {
        this.temperature = b.temperature;
        this.topP = b.topP;
        this.topK = b.topK;
        this.repetitionPenalty = b.repetitionPenalty;
        this.maxTokens = b.maxTokens;
        this.seed = b.seed;
        this.stopSequences = b.stopSequences;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Double temperature = 0.7;
        private Double topP = 0.9;
        private Integer topK = 40;
        private Double repetitionPenalty = 1.05;
        private Integer maxTokens = 512;
        private Long seed = null;               // null → let backend choose
        private String[] stopSequences = null;  // null → no custom stops

        public Builder temperature(double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder topP(double topP) {
            this.topP = topP;
            return this;
        }

        public Builder topK(int topK) {
            this.topK = topK;
            return this;
        }

        public Builder repetitionPenalty(double repetitionPenalty) {
            this.repetitionPenalty = repetitionPenalty;
            return this;
        }

        public Builder maxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder seed(Long seed) {
            this.seed = seed;
            return this;
        }

        public Builder stopSequences(String... stopSequences) {
            this.stopSequences = stopSequences;
            return this;
        }

        public GenerationConfig build() {
            return new GenerationConfig(this);
        }
    }

    public Double temperature()        { return temperature; }
    public Double topP()               { return topP; }
    public Integer topK()              { return topK; }
    public Double repetitionPenalty()  { return repetitionPenalty; }
    public Integer maxTokens()         { return maxTokens; }
    public Long seed()                 { return seed; }
    public String[] stopSequences()    { return stopSequences; }

    /**
     * Convert to parameters expected by oobabooga / text-generation-webui.
     * Adjust keys if your endpoint uses different names.
     */
    public Map<String, Object> toOobaboogaParams() {
        Map<String, Object> map = new HashMap<>();
        if (temperature != null)        map.put("temperature", temperature);
        if (topP != null)               map.put("top_p", topP);
        if (topK != null)               map.put("top_k", topK);
        if (repetitionPenalty != null)  map.put("repetition_penalty", repetitionPenalty);
        if (maxTokens != null)          map.put("max_new_tokens", maxTokens);
        if (seed != null)               map.put("seed", seed);
        if (stopSequences != null)      map.put("stop", stopSequences);
        return map;
    }

    @Override
    public String toString() {
        return "GenerationConfig{" +
                "temperature=" + temperature +
                ", topP=" + topP +
                ", topK=" + topK +
                ", repetitionPenalty=" + repetitionPenalty +
                ", maxTokens=" + maxTokens +
                ", seed=" + seed +
                '}';
    }
}
