package com.careerhub.service;

import com.careerhub.dto.*;
import com.careerhub.entity.*;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.ResumeSectionRepository;
import com.careerhub.repository.TemplateRepository;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private ResumeSectionRepository resumeSectionRepository;

    @Mock
    private TemplateRepository templateRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ResumeServiceImpl resumeService;

    private User user;
    private Template template;
    private Resume resume;
    private ResumeSection section;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.ROLE_USER)
                .build();

        template = Template.builder()
                .id(10L)
                .name("Classic")
                .htmlContent("<html><body>Name: <span th:text=\"${user.firstName}\"></span> Summary: <span th:text=\"${profileSection.content.summary}\"></span></body></html>")
                .build();

        resume = Resume.builder()
                .id(100L)
                .user(user)
                .title("My Software Resume")
                .template(template)
                .sections(new ArrayList<>())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Map<String, Object> contentMap = Map.of("summary", "Senior Developer with 10 years experience");

        section = ResumeSection.builder()
                .id(1000L)
                .resume(resume)
                .type(SectionType.PROFILE)
                .content(contentMap)
                .displayOrder(1)
                .build();

        resume.getSections().add(section);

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
    void createResume_Success() {
        ResumeRequest request = new ResumeRequest("My New Resume", 10L);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(templateRepository.findById(10L)).thenReturn(Optional.of(template));
        when(resumeRepository.save(any(Resume.class))).thenReturn(resume);

        ResumeResponse response = resumeService.createResume(request);

        assertNotNull(response);
        assertEquals("My Software Resume", response.getTitle());
        assertEquals(10L, response.getTemplateId());
        verify(resumeRepository, times(1)).save(any(Resume.class));
    }

    @Test
    void getResume_Success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));

        ResumeResponse response = resumeService.getResume(100L);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("My Software Resume", response.getTitle());
        assertEquals(1, response.getSections().size());
    }

    @Test
    void getResume_Forbidden() {
        User anotherUser = User.builder().id(2L).email("another@example.com").build();
        resume.setUser(anotherUser);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));

        assertThrows(ForbiddenException.class, () -> resumeService.getResume(100L));
    }

    @Test
    void addSection_Success() {
        Map<String, Object> newContent = Map.of("summary", "New updated profile");
        ResumeSectionRequest request = new ResumeSectionRequest("PROFILE", newContent, 1);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        when(resumeSectionRepository.save(any(ResumeSection.class))).thenReturn(section);
        when(resumeRepository.save(any(Resume.class))).thenReturn(resume);

        ResumeSectionResponse response = resumeService.addSection(100L, request);

        assertNotNull(response);
        assertEquals("PROFILE", response.getType());
        verify(resumeSectionRepository, times(1)).save(any(ResumeSection.class));
    }

    @Test
    void exportResumeToPdf_Success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));

        byte[] pdfBytes = resumeService.exportResumeToPdf(100L);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
    }

    @Test
    void getAllTemplates_Success() {
        when(templateRepository.findAll()).thenReturn(List.of(template));

        List<TemplateResponse> responses = resumeService.getAllTemplates();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Classic", responses.get(0).getName());
    }
}
