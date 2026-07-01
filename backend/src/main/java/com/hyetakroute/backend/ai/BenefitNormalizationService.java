package com.hyetakroute.backend.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class BenefitNormalizationService {

    private final String modelName;
    private final String promptVersion;
    private final RawBenefitNormalizationRepository rawRepository;
    private final LlmRunRepository llmRunRepository;
    private final BenefitPersistenceRepository benefitRepository;
    private final BenefitNormalizationPromptBuilder promptBuilder;
    private final GeminiClient geminiClient;
    private final BenefitNormalizationParser parser;

    public BenefitNormalizationService(
            @Value("${app.gms.model}") String modelName,
            @Value("${app.gms.prompt-version}") String promptVersion,
            RawBenefitNormalizationRepository rawRepository,
            LlmRunRepository llmRunRepository,
            BenefitPersistenceRepository benefitRepository,
            BenefitNormalizationPromptBuilder promptBuilder,
            GeminiClient geminiClient,
            BenefitNormalizationParser parser
    ) {
        this.modelName = modelName;
        this.promptVersion = promptVersion;
        this.rawRepository = rawRepository;
        this.llmRunRepository = llmRunRepository;
        this.benefitRepository = benefitRepository;
        this.promptBuilder = promptBuilder;
        this.geminiClient = geminiClient;
        this.parser = parser;
    }

    public BenefitNormalizationResult normalizePending(int limit) {
        List<RawBenefitDocumentForNormalization> documents = rawRepository.findPending(limit);
        int normalized = 0;
        int skipped = 0;
        int failed = 0;

        for (RawBenefitDocumentForNormalization document : documents) {
            String prompt = promptBuilder.build(document);
            Long llmRunId = llmRunRepository.startRun(document.id(), "GMS_GEMINI", modelName, promptVersion, prompt);
            String responseText = null;
            try {
                GeminiResponse response = geminiClient.generate(prompt);
                responseText = response.text();
                NormalizedBenefit benefit = parser.parse(responseText);
                String normalizedJson = parser.extractJson(responseText);

                if (!isPersistable(benefit)) {
                    llmRunRepository.succeed(llmRunId, benefit.confidenceScore(), response.requestTokens(), response.responseTokens(), responseText, normalizedJson);
                    rawRepository.markSkipped(document.id(), "혜택이 아니거나 계산 가능한 할인 정보가 부족합니다.");
                    skipped++;
                    continue;
                }

                Optional<Long> placeId = benefitRepository.matchPlace(benefit, document);
                if (placeId.isEmpty()) {
                    llmRunRepository.succeed(llmRunId, benefit.confidenceScore(), response.requestTokens(), response.responseTokens(), responseText, normalizedJson);
                    rawRepository.markSkipped(document.id(), "기존 장소와 매칭되지 않았습니다: " + benefit.placeName());
                    skipped++;
                    continue;
                }

                Long benefitId = benefitRepository.insertBenefit(benefit, document);
                benefitRepository.linkPlaceBenefit(placeId.get(), benefitId);
                rawRepository.markNormalized(document.id(), benefitId, placeId.get());
                llmRunRepository.succeed(llmRunId, benefit.confidenceScore(), response.requestTokens(), response.responseTokens(), responseText, normalizedJson);
                normalized++;
            } catch (RuntimeException e) {
                llmRunRepository.fail(llmRunId, e.getMessage(), responseText);
                rawRepository.markFailed(document.id(), e.getMessage());
                failed++;
            }
        }

        return new BenefitNormalizationResult(documents.size(), normalized, skipped, failed);
    }

    private boolean isPersistable(NormalizedBenefit benefit) {
        if (!benefit.isBenefit() || !StringUtils.hasText(benefit.title())) {
            return false;
        }
        String discountType = benefit.discountType();
        int discountValue = benefit.discountValue() == null ? 0 : benefit.discountValue();
        if ("AMOUNT".equals(discountType) || "RATE".equals(discountType) || "CASHBACK".equals(discountType)) {
            return discountValue > 0;
        }
        return "FREE".equals(discountType);
    }
}
