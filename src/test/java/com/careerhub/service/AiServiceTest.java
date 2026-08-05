package com.careerhub.service;

import com.careerhub.dto.*;
import com.careerhub.entity.*;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.JobRepository;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private AiClient aiClient;

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JobRepository jobRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    private AiServiceImpl aiService;

    private User user;
    private User otherUser;
    private Resume resume;

    @BeforeEach
    void setUp() {
        aiService = new AiServiceImpl(aiClient, resumeRepository, userRepository, jobRepository, objectMapper);

        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.ROLE_USER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .email("other@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .role(UserRole.ROLE_USER)
                .build();

        resume = Resume.builder()
                .id(100L)
                .user(user)
                .title("My Software Resume")
                .sections(new ArrayList<>())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // Setup mock authentication context
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        lenient().when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        lenient().when(authentication.getName()).thenReturn("test@example.com");
        lenient().when(authentication.isAuthenticated()).thenReturn(true);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testCheckAtsScore_Success() {
        AtsScoreRequest request = new AtsScoreRequest(100L, "Java Software Engineer Job Description");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        
        String fakeAiResponse = "```json\n" +
                "{\n" +
                "  \"matchScore\": 92,\n" +
                "  \"matchedKeywords\": [\"Java\", \"Spring Boot\"],\n" +
                "  \"missingKeywords\": [\"Docker\"],\n" +
                "  \"suggestions\": [\"Add some details about Docker containers\"]\n" +
                "}\n" +
                "```";
        when(aiClient.generate(anyString())).thenReturn(fakeAiResponse);

        AtsScoreResponse response = aiService.checkAtsScore(request);

        assertNotNull(response);
        assertEquals(92, response.getMatchScore());
        assertEquals(2, response.getMatchedKeywords().size());
        assertEquals("Docker", response.getMissingKeywords().get(0));
    }

    @Test
    void testCheckAtsScore_Forbidden() {
        AtsScoreRequest request = new AtsScoreRequest(100L, "Job Description");
        resume.setUser(otherUser); // Owned by other user

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));

        assertThrows(ForbiddenException.class, () -> aiService.checkAtsScore(request));
    }

    @Test
    void testTailorResume_Success() {
        TailorRequest request = new TailorRequest(100L, "Job Description");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        when(aiClient.generate(anyString())).thenReturn("JD-optimized resume text content");

        String result = aiService.tailorResume(request);
        assertEquals("JD-optimized resume text content", result);
    }

    @Test
    void testGenerateSummary_Success() {
        SummaryRequest request = new SummaryRequest(100L);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        when(aiClient.generate(anyString())).thenReturn("This is a professional resume summary");

        String result = aiService.generateSummary(request);
        assertEquals("This is a professional resume summary", result);
    }

    @Test
    void testImproveBullets_Success() {
        BulletsRequest request = new BulletsRequest("Refactored code, scaled DB");
        
        String fakeAiResponse = "[\"Accomplished refactoring code by 20% latency decrease\", \"Scaled DB to handle 10k concurrent requests\"]";
        when(aiClient.generate(anyString())).thenReturn(fakeAiResponse);

        List<String> result = aiService.improveBullets(request);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Accomplished refactoring code by 20% latency decrease", result.get(0));
    }

    @Test
    void testGenerateCoverLetter_Success() {
        CoverLetterRequest request = new CoverLetterRequest(100L, "Job Description", "Google");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        when(aiClient.generate(anyString())).thenReturn("Dear Hiring Manager, I am applying for...");

        String result = aiService.generateCoverLetter(request);
        assertTrue(result.contains("Dear Hiring Manager"));
    }

    @Test
    void testAnalyzeSkillGap_Success() {
        SkillGapRequest request = new SkillGapRequest(100L, 10L);
        Job job = Job.builder()
                .id(10L)
                .title("Software Engineer")
                .company("Google")
                .requirements("AWS and Docker knowledge")
                .build();

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));

        String fakeAiResponse = "{\n" +
                "  \"missingSkills\": [\"AWS\", \"Docker\"],\n" +
                "  \"learningPlan\": \"1. Study AWS core services.\\n2. Learn Docker containerization.\"\n" +
                "}";
        when(aiClient.generate(anyString())).thenReturn(fakeAiResponse);

        SkillGapResponse response = aiService.analyzeSkillGap(request);

        assertNotNull(response);
        assertEquals(2, response.getMissingSkills().size());
        assertEquals("AWS", response.getMissingSkills().get(0));
        assertTrue(response.getLearningPlan().contains("Study AWS"));
    }
}
