package com.careerhub.service;

import com.careerhub.dto.*;
import com.careerhub.entity.Resume;
import com.careerhub.entity.ResumeSection;
import com.careerhub.entity.User;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.exception.ServiceUnavailableException;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.entity.Job;
import com.careerhub.repository.JobRepository;
import com.careerhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiClient aiClient;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ObjectMapper objectMapper;

    @Override
    public AtsScoreResponse checkAtsScore(AtsScoreRequest request) {
        Resume resume = getValidatedResume(request.getResumeId());
        String serializedResume = serializeResume(resume);

        String prompt = "Analyze the following resume against the job description. " +
                "Evaluate matching key skills, missing keywords, and suggest improvements. " +
                "You must return the response as a valid JSON object matching this schema: " +
                "{\n" +
                "  \"matchScore\": 85,\n" +
                "  \"matchedKeywords\": [\"Java\", \"Spring Boot\"],\n" +
                "  \"missingKeywords\": [\"AWS\", \"Kubernetes\"],\n" +
                "  \"suggestions\": [\"Improve summary section.\", \"Add metrics to experience bullets.\"]\n" +
                "}\n" +
                "Only return the raw JSON object, without any markdown formatting blocks or triple backticks.\n\n" +
                "Resume:\n" + serializedResume + "\n\n" +
                "Job Description:\n" + request.getJobDescription();

        String rawResult = aiClient.generate(prompt);
        try {
            String cleanJson = cleanJsonResponse(rawResult);
            return objectMapper.readValue(cleanJson, AtsScoreResponse.class);
        } catch (Exception ex) {
            throw new ServiceUnavailableException("Failed to parse ATS score result from AI: " + ex.getMessage());
        }
    }

    @Override
    public String tailorResume(TailorRequest request) {
        Resume resume = getValidatedResume(request.getResumeId());
        String serializedResume = serializeResume(resume);

        String prompt = "You are an expert resume builder. Tailor the following resume to better align with the " +
                "provided job description. Keep the format professional and factual.\n\n" +
                "Resume:\n" + serializedResume + "\n\n" +
                "Job Description:\n" + request.getJobDescription();

        return aiClient.generate(prompt);
    }

    @Override
    public String generateSummary(SummaryRequest request) {
        Resume resume = getValidatedResume(request.getResumeId());
        String serializedResume = serializeResume(resume);

        String prompt = "Write a concise, professional resume summary (3-4 sentences) based on the following resume contents. " +
                "Highlight key technologies, experience, and impact.\n\n" +
                "Resume contents:\n" + serializedResume;

        return aiClient.generate(prompt);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> improveBullets(BulletsRequest request) {
        String prompt = "You are an expert resume coach. Improve the following raw bullet points using the " +
                "Google X-Y-Z formula (Accomplished [X] as measured by [Y], by doing [Z]). " +
                "You must return the response as a valid JSON array of strings: " +
                "[\"Improved response times by 30% by refactoring the DB pool config\", \"Scaled user onboarding by 15% using a Kafka queue\"]\n" +
                "Only return the raw JSON array, without any markdown formatting blocks or triple backticks.\n\n" +
                "Raw Bullets:\n" + request.getRawText();

        String rawResult = aiClient.generate(prompt);
        try {
            String cleanJson = cleanJsonResponse(rawResult);
            return objectMapper.readValue(cleanJson, List.class);
        } catch (Exception ex) {
            throw new ServiceUnavailableException("Failed to parse bullet points result from AI: " + ex.getMessage());
        }
    }

    @Override
    public String generateCoverLetter(CoverLetterRequest request) {
        Resume resume = getValidatedResume(request.getResumeId());
        String serializedResume = serializeResume(resume);

        String prompt = "Write a customized, professional cover letter to applying at company '" + request.getCompany() + "' " +
                "for a position matching the job description, using details from the resume below to support suitability. " +
                "Keep it professional, engaging, and under 400 words.\n\n" +
                "Resume:\n" + serializedResume + "\n\n" +
                "Job Description:\n" + request.getJobDescription();

        return aiClient.generate(prompt);
    }

    @Override
    public SkillGapResponse analyzeSkillGap(SkillGapRequest request) {
        Resume resume = getValidatedResume(request.getResumeId());
        String serializedResume = serializeResume(resume);

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + request.getJobId()));

        String prompt = "You are a career development assistant. Analyze the candidate's resume against the " +
                "following job posting requirements and identify missing skills. Also provide a structured, " +
                "step-by-step learning plan for the candidate to acquire these missing skills.\n\n" +
                "You must return the response as a valid JSON object matching this schema:\n" +
                "{\n" +
                "  \"missingSkills\": [\"AWS\", \"Docker\"],\n" +
                "  \"learningPlan\": \"1. Learn Docker fundamentals...\\n2. Learn AWS core services...\"\n" +
                "}\n" +
                "Only return the raw JSON object, without any markdown formatting blocks or triple backticks.\n\n" +
                "Resume:\n" + serializedResume + "\n\n" +
                "Job Posting Requirements:\n" + job.getRequirements() + "\n\n" +
                "Job Title: " + job.getTitle() + " at " + job.getCompany();

        String rawResult = aiClient.generate(prompt);
        try {
            String cleanJson = cleanJsonResponse(rawResult);
            return objectMapper.readValue(cleanJson, SkillGapResponse.class);
        } catch (Exception ex) {
            throw new ServiceUnavailableException("Failed to parse skill gap analysis from AI: " + ex.getMessage());
        }
    }

    private String cleanJsonResponse(String response) {
        if (response == null) return "{}";
        String clean = response.trim();
        if (clean.startsWith("```json")) {
            clean = clean.substring(7);
        } else if (clean.startsWith("```")) {
            clean = clean.substring(3);
        }
        if (clean.endsWith("```")) {
            clean = clean.substring(0, clean.length() - 3);
        }
        return clean.trim();
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ForbiddenException("No authenticated session found");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private Resume getValidatedResume(Long resumeId) {
        User currentUser = getCurrentUser();
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with ID: " + resumeId));

        if (!resume.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Access denied: You do not own this resume");
        }
        return resume;
    }

    private String serializeResume(Resume resume) {
        StringBuilder sb = new StringBuilder();
        sb.append("Resume Title: ").append(resume.getTitle()).append("\n\n");
        for (ResumeSection section : resume.getSections()) {
            sb.append("Section: ").append(section.getType()).append("\n");
            sb.append(section.getContent().toString()).append("\n\n");
        }
        return sb.toString();
    }
}
