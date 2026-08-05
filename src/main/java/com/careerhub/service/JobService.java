package com.careerhub.service;

import com.careerhub.dto.JobMatchResponse;
import com.careerhub.dto.JobResponse;

import java.util.List;

public interface JobService {
    List<JobResponse> searchJobs(String search);
    JobResponse getJobById(Long id);
    List<JobMatchResponse> getMatchingJobsForResume(Long resumeId, String userEmail);
}
