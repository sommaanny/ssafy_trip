package com.hyetakroute.backend.ai;

record GeminiResponse(
        String text,
        int requestTokens,
        int responseTokens
) {
}
