package com.careerhub.service;

import com.careerhub.dto.ApplicationRequest;
import com.careerhub.dto.ApplicationResponse;
import com.careerhub.dto.ApplicationStatusUpdateRequest;
import com.careerhub.dto.ApplicationSummaryResponse;
import com.careerhub.entity.*;
import com.careerhub.exception.BadRequestException;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.ApplicationRepository;
import com.careerhub.repository.JobRepository;
import com.careerhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private User user;
    private User otherUser;
    private Job job;
    private Application application;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .role(UserRole.ROLE_USER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .email("other@example.com")
                .build();

        job = Job.builder()
                .id(10L)
                .title("Backend Engineer")
                .company("CareerHub")
                .skills(List.of("Java"))
                .build();

        application = Application.builder()
                .id(100L)
                .user(user)
                .job(job)
                .status(ApplicationStatus.APPLIED)
                .notes("Original Notes")
                .appliedAt(Instant.now())
                .build();
    }

    @Test
    void testCreateApplicationSuccess() {
        ApplicationRequest request = new ApplicationRequest(10L, "Excited to apply!");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByUserIdAndJobId(1L, 10L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenReturn(application);

        ApplicationResponse response = applicationService.createApplication(request, "test@example.com");

        assertNotNull(response);
        assertEquals(ApplicationStatus.APPLIED.name(), response.getStatus());
        verify(applicationRepository, times(1)).save(any(Application.class));
    }

    @Test
    void testCreateApplicationDuplicateThrowsBadRequest() {
        ApplicationRequest request = new ApplicationRequest(10L, "Excited to apply!");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByUserIdAndJobId(1L, 10L)).thenReturn(true);

        assertThrows(BadRequestException.class, () ->
                applicationService.createApplication(request, "test@example.com"));
    }

    @Test
    void testUpdateApplicationStatusSuccess() {
        ApplicationStatusUpdateRequest request = new ApplicationStatusUpdateRequest("INTERVIEWING", "Got interview callback");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(Application.class))).thenReturn(application);

        ApplicationResponse response = applicationService.updateApplicationStatus(100L, request, "test@example.com");

        assertNotNull(response);
        assertEquals(ApplicationStatus.INTERVIEWING.name(), response.getStatus());
    }

    @Test
    void testUpdateApplicationStatusInvalidTransitionThrowsBadRequest() {
        // Direct transition from APPLIED to ACCEPTED is invalid
        ApplicationStatusUpdateRequest request = new ApplicationStatusUpdateRequest("ACCEPTED", "Direct accept");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(application));

        assertThrows(BadRequestException.class, () ->
                applicationService.updateApplicationStatus(100L, request, "test@example.com"));
    }

    @Test
    void testUpdateApplicationStatusForbidden() {
        ApplicationStatusUpdateRequest request = new ApplicationStatusUpdateRequest("INTERVIEWING", "Notes");

        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(application));

        assertThrows(ForbiddenException.class, () ->
                applicationService.updateApplicationStatus(100L, request, "other@example.com"));
    }

    @Test
    void testGetApplicationSummary() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(applicationRepository.findByUserIdOrderByAppliedAtDesc(1L)).thenReturn(List.of(application));

        ApplicationSummaryResponse summary = applicationService.getApplicationSummary("test@example.com");

        assertNotNull(summary);
        assertEquals(1, summary.getTotalCount());
        assertEquals(1L, summary.getStatusCounts().get("APPLIED"));
        assertEquals(0L, summary.getStatusCounts().get("INTERVIEWING"));
    }
}
