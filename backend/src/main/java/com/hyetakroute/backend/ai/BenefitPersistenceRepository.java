package com.hyetakroute.backend.ai;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
class BenefitPersistenceRepository {

    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    BenefitPersistenceRepository(JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    List<PlaceCandidate> findPlaces() {
        return jdbcClient.sql("SELECT id, name, region FROM places ORDER BY id")
                .query((rs, rowNum) -> new PlaceCandidate(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("region")
                ))
                .list();
    }

    Optional<Long> matchPlace(NormalizedBenefit benefit, RawBenefitDocumentForNormalization document) {
        String placeName = normalize(benefit.placeName());
        String title = normalize(document.title());
        String rawText = normalize(document.rawText());

        return findPlaces().stream()
                .filter(place -> benefit.region().isBlank() || place.region().equals(benefit.region()))
                .filter(place -> {
                    String name = normalize(place.name());
                    return (!placeName.isBlank() && (placeName.contains(name) || name.contains(placeName)))
                            || title.contains(name)
                            || rawText.contains(name);
                })
                .sorted((left, right) -> Integer.compare(right.name().length(), left.name().length()))
                .map(PlaceCandidate::id)
                .findFirst();
    }

    Long insertBenefit(NormalizedBenefit benefit, RawBenefitDocumentForNormalization document) {
        Optional<Long> existingBenefitId = findExistingBenefitId(document.sourceUrl());
        if (existingBenefitId.isPresent()) {
            return existingBenefitId.get();
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO benefits
                    (title, benefit_type, region, target_category, discount_type, discount_value,
                     start_date, end_date, condition_text, apply_method, official_url,
                     calculation_type, normalized_status, validation_status, source_name, source_url)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'NORMALIZED', 'VALID', ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, fallback(benefit.title(), document.title()));
            statement.setString(2, benefit.benefitType());
            statement.setString(3, fallback(benefit.region(), "강릉"));
            statement.setString(4, benefit.targetCategory());
            statement.setString(5, benefit.discountType());
            statement.setInt(6, benefit.discountValue() == null ? 0 : benefit.discountValue());
            statement.setObject(7, benefit.startDate());
            statement.setObject(8, benefit.endDate());
            statement.setString(9, benefit.conditionText());
            statement.setString(10, benefit.applyMethod());
            statement.setString(11, fallback(benefit.officialUrl(), document.sourceUrl()));
            statement.setString(12, benefit.calculationType());
            statement.setString(13, "LLM 정제");
            statement.setString(14, document.sourceUrl());
            return statement;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    void linkPlaceBenefit(Long placeId, Long benefitId) {
        Integer exists = jdbcClient.sql("""
                        SELECT COUNT(*)
                        FROM place_benefits
                        WHERE place_id = :placeId AND benefit_id = :benefitId
                        """)
                .param("placeId", placeId)
                .param("benefitId", benefitId)
                .query(Integer.class)
                .single();
        if (exists != null && exists > 0) {
            return;
        }

        jdbcClient.sql("""
                        INSERT INTO place_benefits (place_id, benefit_id)
                        VALUES (:placeId, :benefitId)
                        """)
                .param("placeId", placeId)
                .param("benefitId", benefitId)
                .update();
    }

    private Optional<Long> findExistingBenefitId(String sourceUrl) {
        return jdbcClient.sql("""
                        SELECT id
                        FROM benefits
                        WHERE source_url = :sourceUrl OR official_url = :sourceUrl
                        ORDER BY id
                        LIMIT 1
                        """)
                .param("sourceUrl", sourceUrl)
                .query(Long.class)
                .optional();
    }

    private String fallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("\\s+", "").toLowerCase();
    }

    record PlaceCandidate(Long id, String name, String region) {
    }
}
