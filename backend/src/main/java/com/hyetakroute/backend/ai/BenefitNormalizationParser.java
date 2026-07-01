package com.hyetakroute.backend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
class BenefitNormalizationParser {

    private final ObjectMapper objectMapper;

    BenefitNormalizationParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    NormalizedBenefit parse(String responseText) {
        String json = extractJson(responseText);
        try {
            JsonNode node = objectMapper.readTree(json);
            return new NormalizedBenefit(
                    node.path("isBenefit").asBoolean(false),
                    text(node, "title"),
                    normalizeBenefitType(text(node, "benefitType")),
                    text(node, "region"),
                    nullableText(node, "placeName"),
                    normalizeTargetCategory(text(node, "targetCategory")),
                    normalizeDiscountType(text(node, "discountType")),
                    node.path("discountValue").isNumber() ? node.path("discountValue").asInt(0) : 0,
                    date(node, "startDate"),
                    date(node, "endDate"),
                    text(node, "conditionText"),
                    text(node, "applyMethod"),
                    text(node, "officialUrl"),
                    normalizeCalculationType(text(node, "calculationType")),
                    node.path("confidenceScore").isNumber() ? node.path("confidenceScore").asDouble(0.0) : 0.0
            );
        } catch (RuntimeException | java.io.IOException e) {
            throw new IllegalStateException("LLM 정제 JSON 파싱에 실패했습니다.", e);
        }
    }

    String extractJson(String responseText) {
        String trimmed = responseText.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "");
        }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start < 0 || end < start) {
            throw new IllegalStateException("JSON 객체를 찾을 수 없습니다.");
        }
        return trimmed.substring(start, end + 1);
    }

    private String text(JsonNode node, String fieldName) {
        String value = node.path(fieldName).asText("");
        return value == null ? "" : value.trim();
    }

    private String nullableText(JsonNode node, String fieldName) {
        if (node.path(fieldName).isNull()) {
            return null;
        }
        String value = text(node, fieldName);
        return value.isBlank() || "null".equalsIgnoreCase(value) ? null : value;
    }

    private LocalDate date(JsonNode node, String fieldName) {
        String value = nullableText(node, fieldName);
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private String normalizeBenefitType(String value) {
        return switch (value) {
            case "LOCAL_COUPON", "LOCAL_EVENT", "FREE_EVENT", "STAY_EVENT", "DIGITAL_TOUR_CARD" -> value;
            default -> "OTHER";
        };
    }

    private String normalizeTargetCategory(String value) {
        return switch (value) {
            case "ACCOMMODATION", "TOURIST_SPOT", "EXPERIENCE", "FESTIVAL", "TRANSPORT", "FOOD", "SHOPPING" -> value;
            default -> "OTHER";
        };
    }

    private String normalizeDiscountType(String value) {
        return switch (value) {
            case "AMOUNT", "RATE", "FREE", "CASHBACK", "INFO" -> value;
            default -> "UNKNOWN";
        };
    }

    private String normalizeCalculationType(String value) {
        return switch (value) {
            case "AUTO", "EXTERNAL_REQUIRED" -> value;
            default -> "REFERENCE";
        };
    }
}
