package com.careerhub.service;

import com.careerhub.dto.JobMatchResponse;
import com.careerhub.dto.JobResponse;
import com.careerhub.entity.Job;
import com.careerhub.entity.Resume;
import com.careerhub.entity.ResumeSection;
import com.careerhub.entity.SectionType;
import com.careerhub.entity.User;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.JobRepository;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    @Override
    public List<JobResponse> searchJobs(String search) {
        List<Job> jobs = jobRepository.searchJobs(search);
        return jobs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + id));
        return mapToResponse(job);
    }

    @Override
    public List<JobMatchResponse> getMatchingJobsForResume(Long resumeId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with ID: " + resumeId));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this resume");
        }

        List<String> userSkills = extractSkillsFromResume(resume);
        List<Job> allJobs = jobRepository.findAll();

        List<JobMatchResponse> matches = new ArrayList<>();
        for (Job job : allJobs) {
            List<String> matchedSkills = new ArrayList<>();
            JobResponse jobResponse = mapToResponse(job);
            int matchPercent = calculateMatchPercentage(jobResponse.getSkills(), userSkills, matchedSkills);

            matches.add(JobMatchResponse.builder()
                    .job(jobResponse)
                    .matchPercentage(matchPercent)
                    .matchedSkills(matchedSkills)
                    .build());
        }

        // Sort by match percentage descending
        matches.sort((a, b) -> Integer.compare(b.getMatchPercentage(), a.getMatchPercentage()));
        return matches;
    }

    private JobResponse mapToResponse(Job job) {
        List<String> skillList = new ArrayList<>();
        if (job.getSkills() instanceof List) {
            for (Object o : (List<?>) job.getSkills()) {
                if (o != null) {
                    skillList.add(o.toString());
                }
            }
        }
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .skills(skillList)
                .salary(job.getSalary())
                .build();
    }

    private List<String> extractSkillsFromResume(Resume resume) {
        List<String> userSkills = new ArrayList<>();
        if (resume.getSections() == null) {
            return userSkills;
        }

        for (ResumeSection section : resume.getSections()) {
            if (section.getType() == SectionType.SKILLS) {
                Object content = section.getContent();
                if (content instanceof Map) {
                    Map<?, ?> map = (Map<?, ?>) content;
                    Object skillsVal = map.get("skills");
                    if (skillsVal instanceof List) {
                        for (Object o : (List<?>) skillsVal) {
                            if (o != null) {
                                userSkills.add(o.toString().trim().toLowerCase());
                            }
                        }
                    } else if (skillsVal instanceof String) {
                        for (String s : ((String) skillsVal).split("[,;]")) {
                            if (!s.isBlank()) {
                                userSkills.add(s.trim().toLowerCase());
                            }
                        }
                    }

                    // Extract values of other fields
                    for (Map.Entry<?, ?> entry : map.entrySet()) {
                        if (!"skills".equals(entry.getKey()) && entry.getValue() instanceof String) {
                            for (String s : ((String) entry.getValue()).split("[,;]")) {
                                if (!s.isBlank()) {
                                    userSkills.add(s.trim().toLowerCase());
                                }
                            }
                        }
                    }
                } else if (content instanceof List) {
                    for (Object o : (List<?>) content) {
                        if (o != null) {
                            userSkills.add(o.toString().trim().toLowerCase());
                        }
                    }
                } else if (content != null) {
                    for (String s : content.toString().split("[,;]")) {
                        if (!s.isBlank()) {
                            userSkills.add(s.trim().toLowerCase());
                        }
                    }
                }
            }
        }
        return userSkills;
    }

    private int calculateMatchPercentage(List<String> jobSkills, List<String> userSkills, List<String> matchedSkillsList) {
        if (jobSkills == null || jobSkills.isEmpty()) {
            return 100;
        }

        int matchCount = 0;
        for (String js : jobSkills) {
            String cleanJs = js.trim().toLowerCase();
            boolean matched = false;
            for (String us : userSkills) {
                if (us.contains(cleanJs) || cleanJs.contains(us)) {
                    matched = true;
                    break;
                }
            }
            if (matched) {
                matchCount++;
                matchedSkillsList.add(js);
            }
        }

        return (int) Math.round(((double) matchCount / jobSkills.size()) * 100);
    }
}
