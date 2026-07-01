package com.hyetakroute.backend.benefit;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Repository
public class BenefitRepository {

    private final JdbcClient jdbcClient;

    public BenefitRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Benefit> findAll(String region, String calculationType) {
        JdbcClient.StatementSpec spec = jdbcClient.sql("""
                SELECT id, title, benefit_type, region, target_category, discount_type, discount_value,
                       start_date, end_date, condition_text, apply_method, official_url, calculation_type,
                       source_name, source_url
                FROM benefits
                WHERE validation_status = 'VALID'
                  AND (
                      :region IS NULL
                      OR region = :region
                      OR EXISTS (
                          SELECT 1
                          FROM place_benefits pb
                          JOIN places p ON p.id = pb.place_id
                          WHERE pb.benefit_id = benefits.id
                            AND p.address LIKE CONCAT('%', :region, '%')
                      )
                  )
                  AND (:calculationType IS NULL OR calculation_type = :calculationType)
                ORDER BY id
                """);
        return spec.param("region", blankToNull(region))
                .param("calculationType", calculationType)
                .query(Benefit.class)
                .list();
    }

    public Optional<Benefit> findById(Long id) {
        return jdbcClient.sql("""
                        SELECT id, title, benefit_type, region, target_category, discount_type, discount_value,
                               start_date, end_date, condition_text, apply_method, official_url, calculation_type,
                               source_name, source_url
                        FROM benefits
                        WHERE id = :id AND validation_status = 'VALID'
                        """)
                .param("id", id)
                .query(Benefit.class)
                .optional();
    }

    public List<Benefit> findByPlaceId(Long placeId) {
        return jdbcClient.sql("""
                        SELECT b.id, b.title, b.benefit_type, b.region, b.target_category, b.discount_type,
                               b.discount_value, b.start_date, b.end_date, b.condition_text, b.apply_method,
                               b.official_url, b.calculation_type, b.source_name, b.source_url
                        FROM benefits b
                        JOIN place_benefits pb ON pb.benefit_id = b.id
                        WHERE pb.place_id = :placeId AND b.validation_status = 'VALID'
                        ORDER BY b.id
                        """)
                .param("placeId", placeId)
                .query(Benefit.class)
                .list();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
