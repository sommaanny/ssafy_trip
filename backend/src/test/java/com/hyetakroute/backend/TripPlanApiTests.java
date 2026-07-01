package com.hyetakroute.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TripPlanApiTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void createListDetailAndDeleteTripPlan() throws Exception {
        String token = signupAndToken("trip-user@example.com");

        String createResponse = mockMvc.perform(post("/api/trip-plans")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "강릉 1박 2일 여행",
                                  "region": "강릉",
                                  "startDate": "2026-06-10",
                                  "endDate": "2026-06-11",
                                  "headcount": 4,
                                  "budgetPerPerson": 100000,
                                  "budgetMin": 0,
                                  "budgetMax": 500000,
                                  "selectedBenefitType": "",
                                  "selectedTheme": "",
                                  "days": [
                                    {
                                      "dayNumber": 1,
                                      "tripDate": "2026-06-10",
                                      "items": [
                                        {
                                          "placeId": 1,
                                          "itemType": "ACCOMMODATION",
                                          "title": "녹색도시체험센터",
                                          "address": "강원특별자치도 강릉시 난설헌로 131",
                                          "visitTime": null,
                                          "baseCost": 100000,
                                          "discountAmount": 30000,
                                          "finalCost": 70000,
                                          "memo": "공식 게시글 확인 후 참여/신청",
                                          "sortOrder": 0,
                                          "benefits": [
                                            {
                                              "benefitId": 1,
                                              "calculationType": "AUTO",
                                              "appliedDiscountAmount": 30000,
                                              "note": "녹색도시체험센터 비수기 객실 30% 특별 감면"
                                            }
                                          ]
                                        },
                                        {
                                          "placeId": null,
                                          "itemType": "TRANSPORT",
                                          "title": "서울-강릉 KTX",
                                          "address": "",
                                          "visitTime": null,
                                          "baseCost": 220000,
                                          "discountAmount": 0,
                                          "finalCost": 220000,
                                          "memo": "4인 왕복 기준",
                                          "sortOrder": 1,
                                          "benefits": []
                                        }
                                      ]
                                    },
                                    {
                                      "dayNumber": 2,
                                      "tripDate": "2026-06-11",
                                      "items": []
                                    }
                                  ],
                                  "costSummary": {
                                    "totalCost": 320000,
                                    "autoDiscountTotal": 30000,
                                    "finalEstimatedCost": 290000,
                                    "estimatedCostPerPerson": 72500,
                                    "budgetGapPerPerson": 27500
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tripPlanId").isNumber())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String tripPlanId = createResponse.replaceAll(".*\\\"tripPlanId\\\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/trip-plans").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("강릉 1박 2일 여행"))
                .andExpect(jsonPath("$.data[0].headcount").value(4))
                .andExpect(jsonPath("$.data[0].estimatedCostPerPerson").value(72500));

        mockMvc.perform(get("/api/trip-plans/" + tripPlanId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.days", hasSize(2)))
                .andExpect(jsonPath("$.data.days[0].items", hasSize(2)))
                .andExpect(jsonPath("$.data.days[0].items[0].benefits[0].title").value("녹색도시체험센터 비수기(3월~6월) 객실 30% 특별 감면 안내"))
                .andExpect(jsonPath("$.data.costSummary.finalEstimatedCost").value(290000));

        mockMvc.perform(delete("/api/trip-plans/" + tripPlanId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/trip-plans").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    private String signupAndToken(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "password123",
                                  "nickname": "여행자"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return response.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }
}
