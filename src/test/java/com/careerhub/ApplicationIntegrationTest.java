package com.careerhub;

import com.careerhub.dto.*;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String accessToken;

    @BeforeEach
    void setUp() throws Exception {
        String email = "app.tracker.test@example.com";
        RegisterRequest registerRequest = RegisterRequest.builder()
                .email(email)
                .password("password123")
                .firstName("App")
                .lastName("Tracker")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)));

        LoginRequest loginRequest = LoginRequest.builder()
                .email(email)
                .password("password123")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(), AuthResponse.class);
        accessToken = "Bearer " + authResponse.getToken();
    }

    @Test
    void testApplicationsLifecycle() throws Exception {
        // 1. Create Application
        ApplicationRequest applyRequest = new ApplicationRequest(1L, "Apply notes");
        MvcResult applyResult = mockMvc.perform(post("/api/v1/applications")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ApplicationResponse appResponse = objectMapper.readValue(
                applyResult.getResponse().getContentAsString(), ApplicationResponse.class);
        assertNotNull(appResponse.getId());
        assertEquals("APPLIED", appResponse.getStatus());

        // 2. Get All Applications
        MvcResult listResult = mockMvc.perform(get("/api/v1/applications")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<?> apps = objectMapper.readValue(
                listResult.getResponse().getContentAsString(), List.class);
        assertEquals(1, apps.size());

        // 3. Get Application Summary
        MvcResult summaryResult = mockMvc.perform(get("/api/v1/applications/summary")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        ApplicationSummaryResponse summary = objectMapper.readValue(
                summaryResult.getResponse().getContentAsString(), ApplicationSummaryResponse.class);
        assertEquals(1, summary.getTotalCount());
        assertEquals(1L, summary.getStatusCounts().get("APPLIED"));

        // 4. Update Status (Transition to INTERVIEWING)
        ApplicationStatusUpdateRequest updateRequest = new ApplicationStatusUpdateRequest("INTERVIEWING", "Callback notes");
        MvcResult updateResult = mockMvc.perform(put("/api/v1/applications/" + appResponse.getId() + "/status")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andReturn();

        ApplicationResponse updatedResponse = objectMapper.readValue(
                updateResult.getResponse().getContentAsString(), ApplicationResponse.class);
        assertEquals("INTERVIEWING", updatedResponse.getStatus());

        // 5. Delete Application
        mockMvc.perform(delete("/api/v1/applications/" + appResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isNoContent());

        // Verify delete
        mockMvc.perform(get("/api/v1/applications/" + appResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
    }
}
