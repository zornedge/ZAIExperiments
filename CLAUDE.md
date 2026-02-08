# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

ZAIExperiments is a Java tool for systematically testing local LLM generation parameters (temperature, top-p, top-k, repetition penalty) against a text-generation-webui (oobabooga) backend. It runs parameter sweeps, evaluates output quality with multiple automated filters, and logs results to Excel/HTML for analysis.

## Build & Run

```bash
# Build
./gradlew build

# Run the default main class (SingleRunExample)
./gradlew run

# Run a specific main class (e.g., the parameter sweep)
./gradlew run -PmainClass=com.zornedge.zaiexperiments.ParameterSweepRunner

# Run tests
./gradlew test
```

Java 17+ is required (uses records and text blocks). Gradle wrapper is included.

## Prerequisites

A running oobabooga/text-generation-webui instance is required at `http://localhost:5000` with its OpenAI-compatible API enabled (`/v1/chat/completions` endpoint). The project has no other external service dependencies.

## Architecture

**LLM Client Layer:**
- `LLMClient` - interface with three `chat`/`chatFull` methods (simple, with config, full with raw JSON)
- `OobaboogaClient` - sole implementation; talks to oobabooga's OpenAI-compatible endpoint via `java.net.http`
- `GenerationConfig` - immutable builder for generation parameters (temperature, top_p, top_k, repetition_penalty, max_tokens, seed, stop sequences). Has `toOobaboogaParams()` to convert to the API's expected key names
- `Message`, `ChatResponse`, `ChatFullResponse` - records for request/response data

**Quality Evaluation Pipeline (3 stages, used by ParameterSweepRunner):**
1. `StoryQualityFilter` - deterministic checks: word count bounds, exclamation/ellipsis abuse, repetition ratio, meta-commentary detection, proper ending. Can be auto-configured from max_tokens via `fromMaxTokens()`
2. `RosterNarrationDetector` - structural analysis penalizing "roster narration" anti-patterns (name-leading sentences, filler phrases, one-paragraph-per-character, reaction montages, role-labeling). Scores 0-10
3. `AIJudge` - sends the story back to the same LLM with a critic prompt; parses `SCORE: N` / `COMMENT:` from the response. Uses very low temperature (0.15) for deterministic judging

Final score is a weighted blend: `roster_score * 0.65 + capped_judge_score * 0.35`. Judge score is capped at 7 when roster score is 5-6.

**Logging (all implement `Closeable`):**
- `ExcelExperimentLogger` - appends to/creates `.xlsx` with Apache POI; color-codes judge scores; falls back gracefully when file is locked
- `HtmlExperimentLogger` - generates a standalone HTML report with expandable rows and JSON modals; overwrites each session (no append across runs)
- `CsvExperimentLogger` - simple CSV append logger (no judge score columns)

**Entry Points:**
- `SingleRunExample` (default `mainClass`) - single LLM call, logs to both Excel and HTML
- `ParameterSweepRunner` - nested loop over parameter combinations; filters, judges, and logs only passing results
- `Main` - minimal stub for quick connectivity tests
