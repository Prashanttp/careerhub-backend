package com.careerhub.outreach.service;

import com.careerhub.outreach.config.GeminiConfig;
import com.careerhub.outreach.dto.GeminiRequestDto;
import com.careerhub.outreach.dto.GeminiResponseDto;
import com.careerhub.outreach.dto.GeneratedPitchResponseDto;
import com.careerhub.outreach.entity.CandidateOutreachProfile;
import com.careerhub.outreach.entity.OutreachLead;
import com.careerhub.outreach.entity.OutreachLeadStatus;
import com.careerhub.outreach.entity.OutreachMessage;
import com.careerhub.outreach.repository.CandidateOutreachProfileRepository;
import com.careerhub.outreach.repository.OutreachLeadRepository;
import com.careerhub.outreach.repository.OutreachMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class PitchGeneratorServiceImpl implements PitchGeneratorService {

    private final OutreachLeadRepository leadRepository;
    private final CandidateOutreachProfileRepository profileRepository;
    private final OutreachMessageRepository messageRepository;
    private final GeminiConfig geminiConfig;
    private final WebClient geminiWebClient;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public OutreachMessage generatePitchForLead(Long leadId, Long profileId) {
        OutreachLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new IllegalArgumentException("OutreachLead not found with id: " + leadId));

        CandidateOutreachProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new IllegalArgumentException("CandidateOutreachProfile not found with id: " + profileId));

        // 1. Generate personalized pitch using Gemini
        GeneratedPitchResponseDto pitchDto = callGeminiForPitch(lead, profile);

        // 2. Update OutreachLead match score and status
        lead.setCandidateProfile(profile);
        lead.setStatus(OutreachLeadStatus.PITCH_GENERATED);
        if (pitchDto.getMatchScore() != null) {
            lead.setMatchScore(pitchDto.getMatchScore());
        }
        leadRepository.save(lead);

        // 3. Create or update OutreachMessage
        OutreachMessage message = messageRepository.findByOutreachLeadId(leadId)
                .orElseGet(() -> OutreachMessage.builder()
                        .outreachLead(lead)
                        .build());

        message.setEmailSubject(pitchDto.getEmailSubject());
        message.setEmailBodyHtml(pitchDto.getEmailBodyHtml());
        message.setResumeAttachmentPath(profile.getResumeFilePath());

        OutreachMessage savedMessage = messageRepository.save(message);
        log.info("Successfully generated AI pitch for lead id {} (Company: {}, Role: {}). Match Score: {}",
                leadId, lead.getCompanyName(), lead.getRoleTitle(), lead.getMatchScore());

        return savedMessage;
    }

    private GeneratedPitchResponseDto callGeminiForPitch(OutreachLead lead, CandidateOutreachProfile profile) {
        String candidateName = profile.getUser() != null
                ? profile.getUser().getFirstName() + " " + profile.getUser().getLastName()
                : "Candidate";

        String prompt = """
                You are an elite AI technical recruiter & executive copywriter.
                Your task is to analyze a candidate profile against a target job lead, evaluate the technical match score (0-100), and draft a hyper-personalized, concise cold outreach email.
                
                Candidate Name: %s
                Candidate Skills: %s
                Candidate Raw Resume Text:
                %s
                
                Target Company: %s
                Target Role: %s
                Job Description:
                %s
                
                Email Guidelines:
                - The email body MUST be clean HTML with <p> tags, strictly 4 sentences long.
                - Sentence 1: Enthusiastic hook referencing the specific role at %s.
                - Sentence 2-3: Highlight 1-2 exact project/technical overlaps from candidate's background matching job requirements.
                - Sentence 4: Professional call to action requesting a 10-minute introductory conversation.
                - Do NOT use generic buzzwords or empty filler.
                
                Respond in STRICT JSON with format:
                {
                  "matchScore": 88.5,
                  "whyMatch": "Direct overlap in Java 21, Spring Boot microservices, and PostgreSQL query optimization.",
                  "emailSubject": "Application for %s - %s",
                  "emailBodyHtml": "<p>Hi Hiring Team,</p><p>...</p>"
                }
                """.formatted(
                candidateName,
                String.join(", ", profile.getExtractedSkills()),
                profile.getRawResumeText() != null ? profile.getRawResumeText() : "",
                lead.getCompanyName(),
                lead.getRoleTitle(),
                lead.getJobDescription() != null ? lead.getJobDescription() : "",
                lead.getCompanyName(),
                lead.getRoleTitle(),
                candidateName
        );

        GeminiRequestDto requestBody = GeminiRequestDto.createJsonPrompt(prompt);

        try {
            String uri = geminiConfig.getApiUrl();
            if (StringUtils.hasText(geminiConfig.getApiKey())) {
                uri = uri.contains("?")
                        ? uri + "&key=" + geminiConfig.getApiKey()
                        : uri + "?key=" + geminiConfig.getApiKey();
            }

            GeminiResponseDto response = geminiWebClient.post()
                    .uri(uri)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(GeminiResponseDto.class)
                    .block();

            if (response != null && StringUtils.hasText(response.getFirstCandidateText())) {
                String jsonText = response.getFirstCandidateText();
                return objectMapper.readValue(jsonText, GeneratedPitchResponseDto.class);
            }
        } catch (Exception e) {
            log.error("Failed to generate cold pitch via Gemini API for lead id: {}", lead.getId(), e);
        }

        // Fallback default pitch if Gemini API call fails or returns empty
        return GeneratedPitchResponseDto.builder()
                .matchScore(70.0)
                .whyMatch("Relevant technical skills matching target position.")
                .emailSubject("Application for " + lead.getRoleTitle() + " - " + candidateName)
                .emailBodyHtml("<p>Hi Hiring Team,</p><p>I am reaching out regarding the " + lead.getRoleTitle() + " role at " + lead.getCompanyName() + ".</p><p>With extensive experience in backend software engineering, I am confident in my ability to deliver immediate value to your engineering team.</p><p>I would welcome the opportunity for a brief call to discuss how my background aligns with your current priorities.</p>")
                .build();
    }
}
