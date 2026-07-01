package com.hyetakroute.backend.ai;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class RawBenefitNormalizationRepository {

    private final JdbcClient jdbcClient;

    RawBenefitNormalizationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    List<RawBenefitDocumentForNormalization> findPending(int limit) {
        return jdbcClient.sql("""
                        SELECT id, source_url, title, raw_text, raw_html, image_urls_json, published_at
                        FROM raw_benefit_documents
                        WHERE normalized_status = 'PENDING'
                        ORDER BY id
                        LIMIT :limit
                        """)
                .param("limit", limit)
                .query((rs, rowNum) -> new RawBenefitDocumentForNormalization(
                        rs.getLong("id"),
                        rs.getString("source_url"),
                        rs.getString("title"),
                        rs.getString("raw_text"),
                        rs.getString("raw_html"),
                        rs.getString("image_urls_json"),
                        rs.getObject("published_at", java.time.LocalDate.class)
                ))
                .list();
    }

    void markNormalized(Long rawDocumentId, Long benefitId, Long placeId) {
        jdbcClient.sql("""
                        UPDATE raw_benefit_documents
                        SET normalized_status = 'NORMALIZED',
                            validation_status = 'VALID',
                            normalized_benefit_id = :benefitId,
                            matched_place_id = :placeId,
                            error_message = NULL,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE id = :id
                        """)
                .param("benefitId", benefitId)
                .param("placeId", placeId)
                .param("id", rawDocumentId)
                .update();
    }

    void markSkipped(Long rawDocumentId, String reason) {
        jdbcClient.sql("""
                        UPDATE raw_benefit_documents
                        SET normalized_status = 'SKIPPED',
                            validation_status = 'NEEDS_REVIEW',
                            error_message = :reason,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE id = :id
                        """)
                .param("reason", reason)
                .param("id", rawDocumentId)
                .update();
    }

    void markFailed(Long rawDocumentId, String errorMessage) {
        jdbcClient.sql("""
                        UPDATE raw_benefit_documents
                        SET normalized_status = 'FAILED',
                            validation_status = 'NEEDS_REVIEW',
                            error_message = :errorMessage,
                            updated_at = CURRENT_TIMESTAMP
                        WHERE id = :id
                        """)
                .param("errorMessage", errorMessage)
                .param("id", rawDocumentId)
                .update();
    }
}
