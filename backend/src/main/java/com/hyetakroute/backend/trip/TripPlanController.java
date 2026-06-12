package com.hyetakroute.backend.trip;

import com.hyetakroute.backend.global.response.ApiResponse;
import com.hyetakroute.backend.global.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trip-plans")
public class TripPlanController {

    private final TripPlanService tripPlanService;

    public TripPlanController(TripPlanService tripPlanService) {
        this.tripPlanService = tripPlanService;
    }

    @PostMapping
    public ApiResponse<TripPlanCreateResponse> create(
            @AuthenticationPrincipal AuthUser user,
            @Valid @RequestBody TripPlanCreateRequest request
    ) {
        return ApiResponse.ok(tripPlanService.create(user.id(), request));
    }

    @GetMapping
    public ApiResponse<List<TripPlanListResponse>> list(@AuthenticationPrincipal AuthUser user) {
        return ApiResponse.ok(tripPlanService.findMine(user.id()));
    }

    @GetMapping("/{tripPlanId}")
    public ApiResponse<TripPlanDetailResponse> detail(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long tripPlanId
    ) {
        return ApiResponse.ok(tripPlanService.findDetail(user.id(), tripPlanId));
    }

    @DeleteMapping("/{tripPlanId}")
    public ApiResponse<Void> delete(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long tripPlanId
    ) {
        tripPlanService.delete(user.id(), tripPlanId);
        return ApiResponse.ok();
    }
}
