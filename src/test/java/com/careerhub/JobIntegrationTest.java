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
public class JobIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String accessToken;

    @BeforeEach
    void setUp() throws Exception {
        String email = "job.test@example.com";
        RegisterRequest registerRequest = RegisterRequest.builder()
                .email(email)
                .password("password123")
                .firstName("Job")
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
    void testJobsLifecycleAndMatching() throws Exception {
        // 1. Get all jobs
        MvcResult listResult = mockMvc.perform(get("/api/v1/jobs")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<?> jobs = objectMapper.readValue(
                listResult.getResponse().getContentAsString(), List.class);
        assertFalse(jobs.isEmpty());

        // 2. Search jobs
        MvcResult searchResult = mockMvc.perform(get("/api/v1/jobs?search=Spring")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<?> searchJobs = objectMapper.readValue(
                searchResult.getResponse().getContentAsString(), List.class);
        assertFalse(searchJobs.isEmpty());

        // 3. Get job by ID
        MvcResult singleResult = mockMvc.perform(get("/api/v1/jobs/1")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        JobResponse job = objectMapper.readValue(
                singleResult.getResponse().getContentAsString(), JobResponse.class);
        assertNotNull(job);
        assertEquals(1L, job.getId());

        // 4. Create resume to test matching
        ResumeRequest resumeRequest = new ResumeRequest("Matching Test Resume", 1L);
        MvcResult resumeResult = mockMvc.perform(post("/api/v1/resumes")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resumeRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ResumeResponse resumeResponse = objectMapper.readValue(
                resumeResult.getResponse().getContentAsString(), ResumeResponse.class);

        // Add skills section
        Map<String, Object> skillsContent = Map.of("skills", List.of("Java", "Spring Boot", "PostgreSQL"));
        ResumeSectionRequest sectionRequest = new ResumeSectionRequest("SKILLS", skillsContent, 1);
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sectionRequest)))
                .andExpect(status().isCreated());

        // 5. Test Matching
        MvcResult matchResult = mockMvc.perform(get("/api/v1/jobs/match/" + resumeResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<?> matchesList = objectMapper.readValue(
                matchResult.getResponse().getContentAsString(), List.class);
        assertFalse(matchesList.isEmpty());
    }
}
