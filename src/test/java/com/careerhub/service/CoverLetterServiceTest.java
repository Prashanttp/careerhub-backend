package com.careerhub.service;

import com.careerhub.dto.CoverLetterCreateRequest;
import com.careerhub.dto.CoverLetterResponse;
import com.careerhub.dto.CoverLetterUpdateRequest;
import com.careerhub.entity.*;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.CoverLetterRepository;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoverLetterServiceTest {

    @Mock
    private CoverLetterRepository coverLetterRepository;

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CoverLetterServiceImpl coverLetterService;

    private User user;
    private User otherUser;
    private Resume resume;
    private Resume otherResume;
    private CoverLetter coverLetter;

    @BeforeEach
    void setUp() {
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
                .build();

        resume = Resume.builder()
                .id(10L)
                .user(user)
                .title("My Resume")
                .sections(new ArrayList<>())
                .build();

        otherResume = Resume.builder()
                .id(20L)
                .user(otherUser)
                .title("Other Resume")
                .build();

        coverLetter = CoverLetter.builder()
                .id(100L)
                .user(user)
                .title("Software Engineer Role")
                .company("Google")
                .recipient("Hiring Manager")
                .body("Hello world")
                .resume(resume)
                .build();
    }

    @Test
    void testCreateCoverLetterSuccess() {
        CoverLetterCreateRequest request = new CoverLetterCreateRequest("Software Engineer Role", "Google", "Hiring Manager", "Hello world", 10L);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(10L)).thenReturn(Optional.of(resume));
        when(coverLetterRepository.save(any(CoverLetter.class))).thenReturn(coverLetter);

        CoverLetterResponse response = coverLetterService.createCoverLetter(request, "test@example.com");

        assertNotNull(response);
        assertEquals("Google", response.getCompany());
        verify(coverLetterRepository, times(1)).save(any(CoverLetter.class));
    }

    @Test
    void testCreateCoverLetterOtherResumeThrowsForbidden() {
        CoverLetterCreateRequest request = new CoverLetterCreateRequest("Software Engineer Role", "Google", "Hiring Manager", "Hello world", 20L);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(20L)).thenReturn(Optional.of(otherResume));

        assertThrows(ForbiddenException.class, () ->
                coverLetterService.createCoverLetter(request, "test@example.com"));
    }

    @Test
    void testUpdateCoverLetterForbidden() {
        CoverLetterUpdateRequest request = new CoverLetterUpdateRequest("Software Engineer Role", "Google", "Hiring Manager", "Updated body", 10L);

        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));
        when(coverLetterRepository.findById(100L)).thenReturn(Optional.of(coverLetter));

        assertThrows(ForbiddenException.class, () ->
                coverLetterService.updateCoverLetter(100L, request, "other@example.com"));
    }

    @Test
    void testDeleteCoverLetterSuccess() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(coverLetterRepository.findById(100L)).thenReturn(Optional.of(coverLetter));

        coverLetterService.deleteCoverLetter(100L, "test@example.com");

        verify(coverLetterRepository, times(1)).delete(coverLetter);
    }
}
