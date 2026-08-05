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

    @Test
    void testResumePdfExportWithAllSections() throws Exception {
        // 1. Get templates and find "Classic-Photo"
        MvcResult templatesResult = mockMvc.perform(get("/api/v1/templates")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        List<Map<String, Object>> templatesList = objectMapper.readValue(
                templatesResult.getResponse().getContentAsString(), List.class);

        Long templateId = templatesList.stream()
                .filter(t -> "Classic-Photo".equals(t.get("name")))
                .map(t -> ((Number) t.get("id")).longValue())
                .findFirst()
                .orElse(1L);

        // 2. Create Resume
        ResumeRequest createRequest = new ResumeRequest("Full CV", templateId);
        MvcResult createResult = mockMvc.perform(post("/api/v1/resumes")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        ResumeResponse resumeResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), ResumeResponse.class);

        // 3. Add all 8 section types
        Map<String, Object> personalInfoContent = Map.of(
                "fullName", "Jane Doe",
                "title", "Senior Developer",
                "email", "jane.doe@example.com",
                "phone", "123-456-7890",
                "location", "New York, NY",
                "linkedinUrl", "https://linkedin.com",
                "githubUrl", "https://github.com",
                "portfolioUrl", "https://portfolio.com",
                "leetcodeUrl", "https://leetcode.com"
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("PERSONAL_INFO", personalInfoContent, 1))))
                .andExpect(status().isCreated());

        Map<String, Object> profileContent = Map.of(
                "summary", "Accomplished software engineer with 10+ years experience."
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("PROFILE", profileContent, 2))))
                .andExpect(status().isCreated());

        List<Map<String, Object>> experienceContent = List.of(
                Map.of(
                        "role", "Principal Engineer",
                        "company", "Google",
                        "startDate", "2020-01-01",
                        "endDate", "Present",
                        "location", "Mountain View, CA",
                        "description", "Leading AI and Cloud initiatives.",
                        "bullets", List.of("Built next-gen coding assistants.", "Scaled API platform to 10M rps.")
                )
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("EXPERIENCE", experienceContent, 3))))
                .andExpect(status().isCreated());

        List<Map<String, Object>> educationContent = List.of(
                Map.of(
                        "degree", "Master of Science in Computer Science",
                        "institution", "Stanford University",
                        "startDate", "2018-09-01",
                        "endDate", "2020-06-01",
                        "location", "Stanford, CA",
                        "gpa", "4.0"
                )
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("EDUCATION", educationContent, 4))))
                .andExpect(status().isCreated());

        List<Map<String, Object>> projectsContent = List.of(
                Map.of(
                        "name", "CareerHub App",
                        "link", "https://careerhub.com",
                        "date", "2026",
                        "technologies", "Spring Boot, React, Flying Saucer",
                        "description", "Advanced resume builder platform."
                )
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("PROJECTS", projectsContent, 5))))
                .andExpect(status().isCreated());

        List<Map<String, Object>> certificationsContent = List.of(
                Map.of(
                        "name", "Google Cloud Professional Architect",
                        "issuer", "Google Cloud",
                        "date", "2025-05-12",
                        "description", "Advanced cloud design certificate."
                )
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("CERTIFICATIONS", certificationsContent, 6))))
                .andExpect(status().isCreated());

        List<Map<String, Object>> skillsContent = List.of(
                Map.of(
                        "category", "Languages",
                        "skills", List.of("Java", "Python", "Go")
                )
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("SKILLS", skillsContent, 7))))
                .andExpect(status().isCreated());

        List<Map<String, Object>> achievementsContent = List.of(
                Map.of(
                        "title", "Top Innovator Award",
                        "date", "2024",
                        "description", "Honored for AI innovations."
                )
        );
        mockMvc.perform(post("/api/v1/resumes/" + resumeResponse.getId() + "/sections")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResumeSectionRequest("ACHIEVEMENTS", achievementsContent, 8))))
                .andExpect(status().isCreated());

        // 4. Upload photo
        org.springframework.mock.web.MockMultipartFile mockFile = new org.springframework.mock.web.MockMultipartFile(
                "file", "avatar.png", "image/png", "fake avatar content".getBytes());
        mockMvc.perform(multipart("/api/v1/resumes/" + resumeResponse.getId() + "/photo")
                        .file(mockFile)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk());

        // 5. Call GET /api/v1/resumes/{id}/pdf and verify
        MvcResult pdfResult = mockMvc.perform(get("/api/v1/resumes/" + resumeResponse.getId() + "/pdf")
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andReturn();

        byte[] pdfBytes = pdfResult.getResponse().getContentAsByteArray();
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        assertEquals("application/pdf", pdfResult.getResponse().getContentType());
    }
}
