package com.hyetakroute.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WeekOneApiTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void signupLoginAndMeWork() throws Exception {
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "week1@example.com",
                                  "password": "password123",
                                  "nickname": "강릉러버"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isString())
                .andExpect(jsonPath("$.data.user.email").value("week1@example.com"));

        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "week1@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = loginResponse.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("week1@example.com"))
                .andExpect(jsonPath("$.data.nickname").value("강릉러버"));
    }

    @Test
    void gangneungDemoPlacesAndBenefitsAreQueryable() throws Exception {
        mockMvc.perform(get("/api/places").param("region", "강릉"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].name").value("오죽헌"))
                .andExpect(jsonPath("$.data[1].name").value("강릉 커피축제"))
                .andExpect(jsonPath("$.data[2].name").value("강릉 게스트하우스"));

        mockMvc.perform(get("/api/places/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.place.name").value("오죽헌"))
                .andExpect(jsonPath("$.data.benefits[0].calculationType").value("AUTO"))
                .andExpect(jsonPath("$.data.benefits[0].title").value(containsString("오죽헌")));

        mockMvc.perform(get("/api/places/3/benefits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].calculationType").value("EXTERNAL_REQUIRED"))
                .andExpect(jsonPath("$.data[0].title").value("강원 숙박 할인권"));
    }
}
