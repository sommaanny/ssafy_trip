package com.hyetakroute.backend.trip;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TripPlanService {

    private final TripPlanRepository tripPlanRepository;

    public TripPlanService(TripPlanRepository tripPlanRepository) {
        this.tripPlanRepository = tripPlanRepository;
    }

    @Transactional
    public TripPlanCreateResponse create(Long userId, TripPlanCreateRequest request) {
        Long tripPlanId = tripPlanRepository.create(userId, request);
        return new TripPlanCreateResponse(tripPlanId);
    }

    public List<TripPlanListResponse> findMine(Long userId) {
        return tripPlanRepository.findMine(userId);
    }

    public TripPlanDetailResponse findDetail(Long userId, Long tripPlanId) {
        return tripPlanRepository.findDetail(userId, tripPlanId)
                .orElseThrow(() -> new IllegalArgumentException("여행 계획을 찾을 수 없습니다."));
    }

    @Transactional
    public void delete(Long userId, Long tripPlanId) {
        if (!tripPlanRepository.existsOwnedBy(userId, tripPlanId)) {
            throw new IllegalArgumentException("여행 계획을 찾을 수 없습니다.");
        }
        tripPlanRepository.delete(tripPlanId);
    }
}
