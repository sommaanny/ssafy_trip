package com.hyetakroute.backend.benefit;

import com.hyetakroute.backend.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/benefits")
public class BenefitController {

    private final BenefitRepository benefitRepository;

    public BenefitController(BenefitRepository benefitRepository) {
        this.benefitRepository = benefitRepository;
    }

    @GetMapping
    public ApiResponse<List<Benefit>> benefits(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String calculationType
    ) {
        return ApiResponse.ok(benefitRepository.findAll(region, calculationType));
    }

    @GetMapping("/{benefitId}")
    public ApiResponse<Benefit> benefit(@PathVariable Long benefitId) {
        return ApiResponse.ok(benefitRepository.findById(benefitId)
                .orElseThrow(() -> new IllegalArgumentException("혜택을 찾을 수 없습니다.")));
    }
}
