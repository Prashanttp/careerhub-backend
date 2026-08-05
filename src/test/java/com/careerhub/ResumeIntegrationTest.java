package com.careerhub;

import com.careerhub.dto.*;
import com.careerhub.entity.UserRole;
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
public class ResumeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String accessToken;

    @BeforeEach
    void setUp() throws Exception {
        // Register & login to obtain JWT token
        String email = "resume.test@example.com";
        RegisterRequest registerRequest = RegisterRequest.builder()
                .email(email)
                .password("password123")
                .firstName("Resume")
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
    void testResumeLifecycle() throws Exception {
        // 1. Get templates (Seeded by migration V3)
        MvcResult templatesResult = mockMvc.perform(get("/api/v1/templates")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<?> templates = objectMapper.readValue(
                templatesResult.getResponse().getContentAsString(), List.class);
        assertFalse(templates.isEmpty());

        // 2. Create Resume
        ResumeRequest createRequest = new ResumeRequest("My Resume", 1L); // Using seeded template 1
        MvcResult createResult = mockMvc.perform(post("/api/v1/resumes")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ResumeResponse resumeResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), ResumeResponse.class);
        assertNotNull(resumeResponse.getId());
        assertEquals("My Resume", resumeResponse.getTitle());

        // 3. Add Section to Resume
        Map<String, Object> profileContent = Map.of("summary", "Expert Java Spring developer");
        ResumeSectionRequest sectionRequest = new ResumeSectionRequest("PROFILE", profileContent, 1);

        MvcResult sectionResult = mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sectionRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ResumeSectionResponse sectionResponse = objectMapper.readValue(
                sectionResult.getResponse().getContentAsString(), ResumeSectionResponse.class);
        assertNotNull(sectionResponse.getId());
        assertEquals("PROFILE", sectionResponse.getType());
        
        Map<?, ?> contentMap = (Map<?, ?>) sectionResponse.getContent();
        assertEquals("Expert Java Spring developer", contentMap.get("summary"));

        // 4. Get Resume details
        MvcResult getResult = mockMvc.perform(get("/api/v1/resumes/" + resumeResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        ResumeResponse detailedResponse = objectMapper.readValue(
                getResult.getResponse().getContentAsString(), ResumeResponse.class);
        assertEquals(1, detailedResponse.getSections().size());
        assertEquals("PROFILE", detailedResponse.getSections().get(0).getType());

        // 5. Export to PDF
        MvcResult pdfResult = mockMvc.perform(get("/api/v1/resumes/" + resumeResponse.getId() + "/pdf")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        byte[] pdfBytes = pdfResult.getResponse().getContentAsByteArray();
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        assertEquals("application/pdf", pdfResult.getResponse().getContentType());

        // 6. Delete Resume
        mockMvc.perform(delete("/api/v1/resumes/" + resumeResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isNoContent());

        // 7. Verify deletion (should return 404)
        mockMvc.perform(get("/api/v1/resumes/" + resumeResponse.getId())
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void testResumeOwnershipValidation() throws Exception {
        // Create a resume for first user
        ResumeRequest createRequest = new ResumeRequest("First User Resume", 1L);
        MvcResult createResult = mockMvc.perform(post("/api/v1/resumes")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ResumeResponse resumeResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), ResumeResponse.class);

        // Register second user
        String anotherEmail = "another.user@example.com";
        RegisterRequest registerRequest2 = RegisterRequest.builder()
                .email(anotherEmail)
                .password("password123")
                .firstName("Another")
                .lastName("User")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest2)));

        LoginRequest loginRequest2 = LoginRequest.builder()
                .email(anotherEmail)
                .password("password123")
                .build();

        MvcResult loginResult2 = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest2)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse authResponse2 = objectMapper.readValue(
                loginResult2.getResponse().getContentAsString(), AuthResponse.class);
        String anotherToken = "Bearer " + authResponse2.getToken();

        // Attempt to access first user's resume as second user (should return 403 Forbidden)
        mockMvc.perform(get("/api/v1/resumes/" + resumeResponse.getId())
                        .header("Authorization", anotherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void testPhotoUploadAndRetrieval() throws Exception {
        // 1. Create a resume
        ResumeRequest resumeRequest = new ResumeRequest("Resume with Photo", 1L);
        MvcResult createResult = mockMvc.perform(post("/api/v1/resumes")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resumeRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        ResumeResponse resumeResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), ResumeResponse.class);

        // 2. Upload photo
        org.springframework.mock.web.MockMultipartFile mockFile = new org.springframework.mock.web.MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "fake image content".getBytes());

        mockMvc.perform(multipart("/api/v1/resumes/" + resumeResponse.getId() + "/photo")
                        .file(mockFile)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk());

        // 3. Get photo
        MvcResult getPhotoResult = mockMvc.perform(get("/api/v1/resumes/" + resumeResponse.getId() + "/photo")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        byte[] photoBytes = getPhotoResult.getResponse().getContentAsByteArray();
        assertEquals("fake image content", new String(photoBytes));
    }
}
