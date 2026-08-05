package com.careerhub.service;

import com.careerhub.dto.ApplicationRequest;
import com.careerhub.dto.ApplicationResponse;
import com.careerhub.dto.ApplicationStatusUpdateRequest;
import com.careerhub.dto.ApplicationSummaryResponse;
import com.careerhub.entity.Application;
import com.careerhub.entity.ApplicationStatus;
import com.careerhub.entity.Job;
import com.careerhub.entity.User;
import com.careerhub.exception.BadRequestException;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.ApplicationRepository;
import com.careerhub.repository.JobRepository;
import com.careerhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ApplicationResponse createApplication(ApplicationRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + request.getJobId()));

        if (applicationRepository.existsByUserIdAndJobId(user.getId(), job.getId())) {
            throw new BadRequestException("You have already applied to this job");
        }

        Application application = Application.builder()
                .user(user)
                .job(job)
                .status(ApplicationStatus.APPLIED)
                .notes(request.getNotes())
                .appliedAt(Instant.now())
                .build();

        Application savedApplication = applicationRepository.save(application);
        return mapToResponse(savedApplication);
    }

    @Override
    public List<ApplicationResponse> getApplications(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        List<Application> applications = applicationRepository.findByUserIdOrderByAppliedAtDesc(user.getId());
        return applications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApplicationResponse getApplicationById(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this application");
        }

        return mapToResponse(application);
    }

    @Override
    @Transactional
    public ApplicationResponse updateApplicationStatus(Long id, ApplicationStatusUpdateRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this application");
        }

        ApplicationStatus nextStatus;
        try {
            nextStatus = ApplicationStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + request.getStatus());
        }

        if (!application.getStatus().canTransitionTo(nextStatus)) {
            throw new BadRequestException("Invalid status transition from " + application.getStatus() + " to " + nextStatus);
        }

        application.setStatus(nextStatus);
        if (request.getNotes() != null) {
            application.setNotes(request.getNotes());
        }

        Application updatedApplication = applicationRepository.save(application);
        return mapToResponse(updatedApplication);
    }

    @Override
    @Transactional
    public void deleteApplication(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this application");
        }

        applicationRepository.delete(application);
    }

    @Override
    public ApplicationSummaryResponse getApplicationSummary(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        List<Application> applications = applicationRepository.findByUserIdOrderByAppliedAtDesc(user.getId());

        Map<String, Long> statusCounts = new HashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            statusCounts.put(status.name(), 0L);
        }

        for (Application app : applications) {
            String statusName = app.getStatus().name();
            statusCounts.put(statusName, statusCounts.get(statusName) + 1);
        }

        return ApplicationSummaryResponse.builder()
                .totalCount(applications.size())
                .statusCounts(statusCounts)
                .build();
    }

    private ApplicationResponse mapToResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .company(application.getJob().getCompany())
                .status(application.getStatus().name())
                .notes(application.getNotes())
                .appliedAt(application.getAppliedAt())
                .build();
    }
}
