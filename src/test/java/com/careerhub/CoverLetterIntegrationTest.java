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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CoverLetterIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String accessToken;

    @BeforeEach
    void setUp() throws Exception {
        String email = "cl.test@example.com";
        RegisterRequest registerRequest = RegisterRequest.builder()
                .email(email)
                .password("password123")
                .firstName("CL")
                .lastName("Tester")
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
    void testCoverLetterLifecycle() throws Exception {
        // 1. Create Cover Letter
        CoverLetterCreateRequest createRequest = new CoverLetterCreateRequest(
                "Backend Engineer Role", "Google", "Hiring Manager", "I am writing to express my interest...", null);

        MvcResult createResult = mockMvc.perform(post("/api/v1/cover-letters")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        CoverLetterResponse clResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), CoverLetterResponse.class);
        assertNotNull(clResponse.getId());
        assertEquals("Google", clResponse.getCompany());

        // 2. Get All Cover Letters
        MvcResult listResult = mockMvc.perform(get("/api/v1/cover-letters")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<?> list = objectMapper.readValue(
                listResult.getResponse().getContentAsString(), List.class);
        assertFalse(list.isEmpty());

        // 3. Get Details
        mockMvc.perform(get("/api/v1/cover-letters/" + clResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isOk());

        // 4. Update Cover Letter
        CoverLetterUpdateRequest updateRequest = new CoverLetterUpdateRequest(
                "Updated Role", "Google", "Lead Engineer", "Updated Cover Letter Body", null);

        MvcResult updateResult = mockMvc.perform(put("/api/v1/cover-letters/" + clResponse.getId())
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andReturn();

        CoverLetterResponse updatedResponse = objectMapper.readValue(
                updateResult.getResponse().getContentAsString(), CoverLetterResponse.class);
        assertEquals("Lead Engineer", updatedResponse.getRecipient());

        // 5. Export to PDF
        mockMvc.perform(get("/api/v1/cover-letters/" + clResponse.getId() + "/pdf")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk());

        // 6. Delete Cover Letter
        mockMvc.perform(delete("/api/v1/cover-letters/" + clResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isNoContent());
    }
}
