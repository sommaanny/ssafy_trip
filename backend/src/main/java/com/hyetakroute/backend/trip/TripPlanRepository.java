package com.hyetakroute.backend.trip;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TripPlanRepository {

    private final JdbcClient jdbcClient;
    private final JdbcTemplate jdbcTemplate;

    public TripPlanRepository(JdbcClient jdbcClient, JdbcTemplate jdbcTemplate) {
        this.jdbcClient = jdbcClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long create(Long userId, TripPlanCreateRequest request) {
        Long tripPlanId = insertTripPlan(userId, request);
        for (TripDayRequest day : request.days()) {
            Long tripDayId = insertTripDay(tripPlanId, day);
            for (PlanItemRequest item : day.items()) {
                Long planItemId = insertPlanItem(tripDayId, item);
                for (PlanItemBenefitRequest benefit : item.benefits()) {
                    insertPlanItemBenefit(planItemId, benefit);
                }
            }
        }
        insertCostSummary(tripPlanId, request.costSummary());
        return tripPlanId;
    }

    public List<TripPlanListResponse> findMine(Long userId) {
        return jdbcClient.sql("""
                        SELECT tp.id, tp.title, tp.region, tp.start_date, tp.end_date, tp.headcount,
                               tcs.final_estimated_cost, tcs.estimated_cost_per_person, tp.updated_at
                        FROM trip_plans tp
                        LEFT JOIN trip_cost_summaries tcs ON tcs.trip_plan_id = tp.id
                        WHERE tp.user_id = :userId
                        ORDER BY tp.updated_at DESC, tp.id DESC
                        """)
                .param("userId", userId)
                .query((rs, rowNum) -> new TripPlanListResponse(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("region"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getInt("headcount"),
                        rs.getInt("final_estimated_cost"),
                        rs.getInt("estimated_cost_per_person"),
                        toLocalDateTime(rs.getTimestamp("updated_at"))
                ))
                .list();
    }

    public Optional<TripPlanDetailResponse> findDetail(Long userId, Long tripPlanId) {
        TripPlanHeader header = jdbcClient.sql("""
                        SELECT tp.id, tp.title, tp.region, tp.start_date, tp.end_date, tp.headcount,
                               tp.budget_per_person, tp.budget_min, tp.budget_max,
                               tp.selected_benefit_type, tp.selected_theme, tp.created_at, tp.updated_at,
                               tcs.total_cost, tcs.auto_discount_total, tcs.final_estimated_cost,
                               tcs.estimated_cost_per_person, tcs.budget_gap_per_person, tcs.calculated_at
                        FROM trip_plans tp
                        LEFT JOIN trip_cost_summaries tcs ON tcs.trip_plan_id = tp.id
                        WHERE tp.id = :tripPlanId AND tp.user_id = :userId
                        """)
                .param("tripPlanId", tripPlanId)
                .param("userId", userId)
                .query((rs, rowNum) -> new TripPlanHeader(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("region"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getInt("headcount"),
                        rs.getInt("budget_per_person"),
                        nullableInt(rs.getObject("budget_min")),
                        nullableInt(rs.getObject("budget_max")),
                        rs.getString("selected_benefit_type"),
                        rs.getString("selected_theme"),
                        toLocalDateTime(rs.getTimestamp("created_at")),
                        toLocalDateTime(rs.getTimestamp("updated_at")),
                        new TripCostSummaryResponse(
                                rs.getInt("total_cost"),
                                rs.getInt("auto_discount_total"),
                                rs.getInt("final_estimated_cost"),
                                rs.getInt("estimated_cost_per_person"),
                                rs.getInt("budget_gap_per_person")
                        )
                ))
                .optional()
                .orElse(null);

        if (header == null) {
            return Optional.empty();
        }

        Map<Long, TripDayDetailBuilder> dayMap = new LinkedHashMap<>();
        jdbcTemplate.query("""
                        SELECT td.id AS trip_day_id, td.day_number, td.trip_date,
                               pi.id AS plan_item_id, pi.place_id, pi.item_type, pi.title AS item_title,
                               pi.address, pi.visit_time, pi.base_cost, pi.discount_amount, pi.final_cost,
                               pi.memo, pi.sort_order
                        FROM trip_days td
                        LEFT JOIN plan_items pi ON pi.trip_day_id = td.id
                        WHERE td.trip_plan_id = ?
                        ORDER BY td.day_number, pi.sort_order, pi.id
                        """,
                ps -> ps.setLong(1, tripPlanId),
                rs -> {
                    while (rs.next()) {
                        Long dayId = rs.getLong("trip_day_id");
                        int dayNumber = rs.getInt("day_number");
                        LocalDate tripDate = rs.getDate("trip_date").toLocalDate();
                        TripDayDetailBuilder builder = dayMap.computeIfAbsent(dayId, id -> new TripDayDetailBuilder(dayNumber, tripDate));
                        Long itemId = nullableLong(rs.getObject("plan_item_id"));
                        if (itemId != null) {
                            builder.items.add(new PlanItemDetailResponse(
                                    itemId,
                                    nullableLong(rs.getObject("place_id")),
                                    rs.getString("item_type"),
                                    rs.getString("item_title"),
                                    rs.getString("address"),
                                    toLocalTime(rs.getTime("visit_time")),
                                    rs.getInt("base_cost"),
                                    rs.getInt("discount_amount"),
                                    rs.getInt("final_cost"),
                                    rs.getString("memo"),
                                    rs.getInt("sort_order"),
                                    findItemBenefits(itemId)
                            ));
                        }
                    }
                    return null;
                });

        List<TripDayDetailResponse> days = dayMap.values().stream()
                .map(builder -> new TripDayDetailResponse(builder.dayNumber, builder.tripDate, builder.items))
                .toList();

        return Optional.of(new TripPlanDetailResponse(
                header.id,
                header.title,
                header.region,
                header.startDate,
                header.endDate,
                header.headcount,
                header.budgetPerPerson,
                header.budgetMin,
                header.budgetMax,
                header.selectedBenefitType,
                header.selectedTheme,
                header.costSummary,
                days,
                header.createdAt,
                header.updatedAt
        ));
    }

    public boolean existsOwnedBy(Long userId, Long tripPlanId) {
        Integer count = jdbcClient.sql("SELECT COUNT(*) FROM trip_plans WHERE id = :tripPlanId AND user_id = :userId")
                .param("tripPlanId", tripPlanId)
                .param("userId", userId)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    public void delete(Long tripPlanId) {
        List<Long> dayIds = jdbcClient.sql("SELECT id FROM trip_days WHERE trip_plan_id = :tripPlanId")
                .param("tripPlanId", tripPlanId)
                .query(Long.class)
                .list();
        for (Long dayId : dayIds) {
            List<Long> itemIds = jdbcClient.sql("SELECT id FROM plan_items WHERE trip_day_id = :dayId")
                    .param("dayId", dayId)
                    .query(Long.class)
                    .list();
            for (Long itemId : itemIds) {
                jdbcClient.sql("DELETE FROM plan_item_benefits WHERE plan_item_id = :itemId")
                        .param("itemId", itemId)
                        .update();
            }
            jdbcClient.sql("DELETE FROM plan_items WHERE trip_day_id = :dayId")
                    .param("dayId", dayId)
                    .update();
        }
        jdbcClient.sql("DELETE FROM trip_cost_summaries WHERE trip_plan_id = :tripPlanId")
                .param("tripPlanId", tripPlanId)
                .update();
        jdbcClient.sql("DELETE FROM trip_days WHERE trip_plan_id = :tripPlanId")
                .param("tripPlanId", tripPlanId)
                .update();
        jdbcClient.sql("DELETE FROM trip_plans WHERE id = :tripPlanId")
                .param("tripPlanId", tripPlanId)
                .update();
    }

    private Long insertTripPlan(Long userId, TripPlanCreateRequest request) {
        return insertAndReturnId("""
                        INSERT INTO trip_plans
                        (user_id, title, region, start_date, end_date, headcount, budget_per_person,
                         budget_min, budget_max, selected_benefit_type, selected_theme)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                userId,
                request.title(),
                request.region(),
                Date.valueOf(request.startDate()),
                Date.valueOf(request.endDate()),
                request.headcount(),
                request.budgetPerPerson(),
                request.budgetMin(),
                request.budgetMax(),
                request.selectedBenefitType(),
                request.selectedTheme()
        );
    }

    private Long insertTripDay(Long tripPlanId, TripDayRequest day) {
        return insertAndReturnId("""
                        INSERT INTO trip_days (trip_plan_id, day_number, trip_date)
                        VALUES (?, ?, ?)
                        """,
                tripPlanId,
                day.dayNumber(),
                Date.valueOf(day.tripDate())
        );
    }

    private Long insertPlanItem(Long tripDayId, PlanItemRequest item) {
        return insertAndReturnId("""
                        INSERT INTO plan_items
                        (trip_day_id, place_id, item_type, title, address, visit_time, base_cost,
                         discount_amount, final_cost, memo, sort_order)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                tripDayId,
                item.placeId(),
                item.itemType(),
                item.title(),
                item.address(),
                item.visitTime() == null ? null : Time.valueOf(item.visitTime()),
                item.baseCost(),
                item.discountAmount(),
                item.finalCost(),
                item.memo(),
                item.sortOrder()
        );
    }

    private void insertPlanItemBenefit(Long planItemId, PlanItemBenefitRequest benefit) {
        jdbcClient.sql("""
                        INSERT INTO plan_item_benefits
                        (plan_item_id, benefit_id, calculation_type, applied_discount_amount, note)
                        VALUES (:planItemId, :benefitId, :calculationType, :appliedDiscountAmount, :note)
                        """)
                .param("planItemId", planItemId)
                .param("benefitId", benefit.benefitId())
                .param("calculationType", benefit.calculationType())
                .param("appliedDiscountAmount", benefit.appliedDiscountAmount())
                .param("note", benefit.note())
                .update();
    }

    private void insertCostSummary(Long tripPlanId, TripCostSummaryRequest summary) {
        jdbcClient.sql("""
                        INSERT INTO trip_cost_summaries
                        (trip_plan_id, total_cost, auto_discount_total, final_estimated_cost,
                         estimated_cost_per_person, budget_gap_per_person)
                        VALUES (:tripPlanId, :totalCost, :autoDiscountTotal, :finalEstimatedCost,
                                :estimatedCostPerPerson, :budgetGapPerPerson)
                        """)
                .param("tripPlanId", tripPlanId)
                .param("totalCost", summary.totalCost())
                .param("autoDiscountTotal", summary.autoDiscountTotal())
                .param("finalEstimatedCost", summary.finalEstimatedCost())
                .param("estimatedCostPerPerson", summary.estimatedCostPerPerson())
                .param("budgetGapPerPerson", summary.budgetGapPerPerson())
                .update();
    }

    private List<PlanItemBenefitDetailResponse> findItemBenefits(Long planItemId) {
        return jdbcClient.sql("""
                        SELECT pib.benefit_id, b.title, pib.calculation_type,
                               pib.applied_discount_amount, pib.note
                        FROM plan_item_benefits pib
                        JOIN benefits b ON b.id = pib.benefit_id
                        WHERE pib.plan_item_id = :planItemId
                        ORDER BY pib.id
                        """)
                .param("planItemId", planItemId)
                .query((rs, rowNum) -> new PlanItemBenefitDetailResponse(
                        rs.getLong("benefit_id"),
                        rs.getString("title"),
                        rs.getString("calculation_type"),
                        rs.getInt("applied_discount_amount"),
                        rs.getString("note")
                ))
                .list();
    }

    private Long insertAndReturnId(String sql, Object... params) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id"});
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            return statement;
        }, keyHolder);
        Map<String, Object> keys = keyHolder.getKeys();
        Number key = keys == null ? null : (Number) keys.get("id");
        if (key == null) {
            key = keyHolder.getKey();
        }
        if (key == null) {
            throw new IllegalStateException("ID 생성에 실패했습니다.");
        }
        return key.longValue();
    }

    private static Integer nullableInt(Object value) {
        return value == null ? null : ((Number) value).intValue();
    }

    private static Long nullableLong(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private static LocalTime toLocalTime(Time time) {
        return time == null ? null : time.toLocalTime();
    }

    private record TripPlanHeader(
            Long id,
            String title,
            String region,
            LocalDate startDate,
            LocalDate endDate,
            Integer headcount,
            Integer budgetPerPerson,
            Integer budgetMin,
            Integer budgetMax,
            String selectedBenefitType,
            String selectedTheme,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            TripCostSummaryResponse costSummary
    ) {
    }

    private static class TripDayDetailBuilder {
        private final Integer dayNumber;
        private final LocalDate tripDate;
        private final List<PlanItemDetailResponse> items = new ArrayList<>();

        private TripDayDetailBuilder(Integer dayNumber, LocalDate tripDate) {
            this.dayNumber = dayNumber;
            this.tripDate = tripDate;
        }
    }
}
