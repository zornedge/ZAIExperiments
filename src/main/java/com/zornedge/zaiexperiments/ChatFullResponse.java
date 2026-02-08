package com.zornedge.zaiexperiments;

public record ChatFullResponse(
        String text,
        String rawRequestJson,
        String rawResponseJson
) {}