package com.careerhub.outreach.service;

import com.careerhub.entity.User;
import com.careerhub.outreach.config.GeminiConfig;
import com.careerhub.outreach.dto.GeminiRequestDto;
import com.careerhub.outreach.dto.GeminiResponseDto;
import com.careerhub.outreach.dto.ParsedSkillsResponseDto;
import com.careerhub.outreach.entity.CandidateOutreachProfile;
import com.careerhub.outreach.repository.CandidateOutreachProfileRepository;
import com.careerhub.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeParserServiceImpl implements ResumeParserService {

    private final CandidateOutreachProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final GeminiConfig geminiConfig;
    private final WebClient geminiWebClient;
    private final ObjectMapper objectMapper;

    @Value("${file.upload-dir:uploads/resumes}")
    private String uploadDir;

    @Override
    public String extractTextFromPdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("Successfully extracted {} characters of text from PDF resume: {}",
                    text != null ? text.length() : 0, file.getOriginalFilename());
            return text;
        } catch (IOException e) {
            log.error("Failed to parse PDF resume text for file: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Could not extract text from uploaded PDF resume", e);
        }
    }

    @Override
    @Transactional
    public CandidateOutreachProfile parseAndSaveProfile(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // 1. Save uploaded file to local disk
        String savedFilePath = saveFileToLocalDisk(file);

        // 2. Extract PDF text
        String rawResumeText = extractTextFromPdf(file);

        // 3. Invoke Gemini API to extract skills and target roles
        ParsedSkillsResponseDto parsedSkills = extractSkillsWithGemini(rawResumeText);

        // 4. Save or update CandidateOutreachProfile
        CandidateOutreachProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> CandidateOutreachProfile.builder()
                        .user(user)
                        .build());

        profile.setRawResumeText(rawResumeText);
        profile.setResumeFilePath(savedFilePath);
        if (parsedSkills != null) {
            if (parsedSkills.getExtractedSkills() != null) {
                profile.setExtractedSkills(parsedSkills.getExtractedSkills());
            }
            if (parsedSkills.getTargetTitles() != null) {
                profile.setTargetTitles(parsedSkills.getTargetTitles());
            }
        }

        CandidateOutreachProfile savedProfile = profileRepository.save(profile);
        log.info("Saved candidate outreach profile for user id {}: {} skills, {} target titles",
                userId, savedProfile.getExtractedSkills().size(), savedProfile.getTargetTitles().size());

        return savedProfile;
    }

    private String saveFileToLocalDisk(MultipartFile file) {
        try {
            Path targetDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(targetDirectory);

            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf");
            String storedFilename = UUID.randomUUID() + "_" + originalFilename;
            Path targetPath = targetDirectory.resolve(storedFilename);

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath.toString();
        } catch (IOException e) {
            log.error("Failed to store resume file on local disk", e);
            throw new RuntimeException("Could not store uploaded resume file", e);
        }
    }

    private ParsedSkillsResponseDto extractSkillsWithGemini(String resumeText) {
        String prompt = """
                You are an expert technical recruiter AI.
                Analyze the following candidate resume text and extract:
                1. Key technical skills (languages, frameworks, tools, cloud platforms, databases, methodologies).
                2. Target job titles suitable for this candidate.
                
                Respond in STRICT JSON using the following structure:
                {
                  "extractedSkills": ["Java", "Spring Boot", "PostgreSQL", "Docker", "AWS"],
                  "targetTitles": ["Senior Java Engineer", "Backend Developer"]
                }
                
                Resume Text:
                %s
                """.formatted(resumeText);

        GeminiRequestDto requestBody = GeminiRequestDto.createJsonPrompt(prompt);

        try {
            String uri = geminiConfig.getApiUrl();
            if (StringUtils.hasText(geminiConfig.getApiKey())) {
                uri = uri.contains("?")
                        ? uri + "&key=" + geminiConfig.getApiKey()
                        : uri + "?key=" + geminiConfig.getApiKey();
            }

            GeminiResponseDto geminiResponse = geminiWebClient.post()
                    .uri(uri)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(GeminiResponseDto.class)
                    .block();

            if (geminiResponse != null && StringUtils.hasText(geminiResponse.getFirstCandidateText())) {
                String jsonText = geminiResponse.getFirstCandidateText();
                return objectMapper.readValue(jsonText, ParsedSkillsResponseDto.class);
            }
        } catch (Exception e) {
            log.error("Error calling Gemini API for resume skill extraction", e);
        }

        return ParsedSkillsResponseDto.builder()
                .extractedSkills(Collections.emptyList())
                .targetTitles(Collections.emptyList())
                .build();
    }
}
