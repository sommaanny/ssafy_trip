package com.hyetakroute.backend.place;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Repository
public class PlaceRepository {

    private final JdbcClient jdbcClient;

    public PlaceRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Place> findAll(String region, String theme, String category, String benefitType, Integer budgetMax) {
        String benefitFilter = StringUtils.hasText(benefitType)
                ? " AND EXISTS (SELECT 1 FROM place_benefits pb JOIN benefits b ON b.id = pb.benefit_id WHERE pb.place_id = p.id AND b.benefit_type = :benefitType)"
                : "";
        JdbcClient.StatementSpec spec = jdbcClient.sql("""
                SELECT p.id, p.name, p.category, p.region, p.address, p.latitude, p.longitude,
                       p.description, p.theme, p.base_cost, p.source_url
                FROM places p
                WHERE (:region IS NULL OR p.region = :region OR p.address LIKE CONCAT('%', :region, '%'))
                  AND (:theme IS NULL OR p.theme = :theme)
                  AND (:category IS NULL OR p.category = :category)
                  AND (:budgetMax IS NULL OR p.base_cost <= :budgetMax)
                """ + benefitFilter + "\nORDER BY p.id");

        spec = spec.param("region", blankToNull(region))
                .param("theme", blankToNull(theme))
                .param("category", blankToNull(category))
                .param("budgetMax", budgetMax);
        if (StringUtils.hasText(benefitType)) {
            spec = spec.param("benefitType", benefitType);
        }
        return spec.query(Place.class).list();
    }

    public Optional<Place> findById(Long id) {
        return jdbcClient.sql("""
                        SELECT id, name, category, region, address, latitude, longitude,
                               description, theme, base_cost, source_url
                        FROM places
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(Place.class)
                .optional();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
