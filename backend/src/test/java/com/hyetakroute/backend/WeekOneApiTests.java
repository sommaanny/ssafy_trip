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
                .andExpect(jsonPath("$.data.nickname").value("강릉러버"))
                .andExpect(jsonPath("$.data.role").value("USER"));
    }

    @Test
    void gangneungDemoPlacesAndBenefitsAreQueryable() throws Exception {
        mockMvc.perform(get("/api/places").param("region", "강릉"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(9)))
                .andExpect(jsonPath("$.data[0].name").value("녹색도시체험센터"))
                .andExpect(jsonPath("$.data[0].address").value("강원특별자치도 강릉시 난설헌로 131"))
                .andExpect(jsonPath("$.data[6].name").value("강릉 월화거리"));

        mockMvc.perform(get("/api/places/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.place.name").value("녹색도시체험센터"))
                .andExpect(jsonPath("$.data.benefits[0].calculationType").value("AUTO"))
                .andExpect(jsonPath("$.data.benefits[0].title").value(containsString("30% 특별 감면")));

        mockMvc.perform(get("/api/places/2/benefits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].calculationType").value("REFERENCE"))
                .andExpect(jsonPath("$.data[0].title").value(containsString("체즈베")));
    }

    @Test
    void adminBatchOverviewIsQueryableWithAuth() throws Exception {
        String userToken = signupAndToken("batch-user@example.com");

        mockMvc.perform(get("/api/admin/batch/overview").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        String adminToken = loginAndToken("admin", "ssafy!1234");

        mockMvc.perform(get("/api/admin/batch/overview").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.executions").isArray())
                .andExpect(jsonPath("$.data.rawDocumentStatuses").isArray())
                .andExpect(jsonPath("$.data.llmRunStatuses").isArray())
                .andExpect(jsonPath("$.data.recentRawDocuments").isArray())
                .andExpect(jsonPath("$.data.placeCount").isNumber())
                .andExpect(jsonPath("$.data.benefitCount").isNumber());
    }

    private String loginAndToken(String email, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("ADMIN"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return response.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }

    private String signupAndToken(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "password123",
                                  "nickname": "배치관리자"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return response.replaceAll(".*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }
}
