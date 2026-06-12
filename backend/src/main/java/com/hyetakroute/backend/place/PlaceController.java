package com.hyetakroute.backend.place;

import com.hyetakroute.backend.benefit.Benefit;
import com.hyetakroute.backend.benefit.BenefitRepository;
import com.hyetakroute.backend.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceRepository placeRepository;
    private final BenefitRepository benefitRepository;

    public PlaceController(PlaceRepository placeRepository, BenefitRepository benefitRepository) {
        this.placeRepository = placeRepository;
        this.benefitRepository = benefitRepository;
    }

    @GetMapping
    public ApiResponse<List<Place>> places(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String theme,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String benefitType,
            @RequestParam(required = false) Integer budgetMax
    ) {
        return ApiResponse.ok(placeRepository.findAll(region, theme, category, benefitType, budgetMax));
    }

    @GetMapping("/{placeId}")
    public ApiResponse<PlaceDetailResponse> place(@PathVariable Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new IllegalArgumentException("장소를 찾을 수 없습니다."));
        return ApiResponse.ok(new PlaceDetailResponse(place, benefitRepository.findByPlaceId(placeId)));
    }

    @GetMapping("/{placeId}/benefits")
    public ApiResponse<List<Benefit>> placeBenefits(@PathVariable Long placeId) {
        return ApiResponse.ok(benefitRepository.findByPlaceId(placeId));
    }
}
