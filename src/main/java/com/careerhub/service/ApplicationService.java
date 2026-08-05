package com.careerhub.service;

import com.careerhub.dto.ApplicationRequest;
import com.careerhub.dto.ApplicationResponse;
import com.careerhub.dto.ApplicationStatusUpdateRequest;
import com.careerhub.dto.ApplicationSummaryResponse;

import java.util.List;

public interface ApplicationService {
    ApplicationResponse createApplication(ApplicationRequest request, String userEmail);
    List<ApplicationResponse> getApplications(String userEmail);
    ApplicationResponse getApplicationById(Long id, String userEmail);
    ApplicationResponse updateApplicationStatus(Long id, ApplicationStatusUpdateRequest request, String userEmail);
    void deleteApplication(Long id, String userEmail);
    ApplicationSummaryResponse getApplicationSummary(String userEmail);
}
