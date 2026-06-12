package com.hyetakroute.backend.place;

import com.hyetakroute.backend.benefit.Benefit;

import java.util.List;

public record PlaceDetailResponse(Place place, List<Benefit> benefits) {
}
