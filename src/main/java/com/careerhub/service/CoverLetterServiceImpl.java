package com.careerhub.service;

import com.careerhub.dto.CoverLetterCreateRequest;
import com.careerhub.dto.CoverLetterResponse;
import com.careerhub.dto.CoverLetterUpdateRequest;
import com.careerhub.entity.CoverLetter;
import com.careerhub.entity.Resume;
import com.careerhub.entity.ResumeSection;
import com.careerhub.entity.SectionType;
import com.careerhub.entity.User;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.CoverLetterRepository;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.StringTemplateResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoverLetterServiceImpl implements CoverLetterService {

    private final CoverLetterRepository coverLetterRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CoverLetterResponse createCoverLetter(CoverLetterCreateRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Resume resume = null;
        if (request.getResumeId() != null) {
            resume = resumeRepository.findById(request.getResumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume not found with ID: " + request.getResumeId()));
            if (!resume.getUser().getId().equals(user.getId())) {
                throw new ForbiddenException("Access denied: You do not own this resume");
            }
        }

        CoverLetter coverLetter = CoverLetter.builder()
                .user(user)
                .title(request.getTitle())
                .company(request.getCompany())
                .recipient(request.getRecipient())
                .body(request.getBody())
                .resume(resume)
                .build();

        CoverLetter saved = coverLetterRepository.save(coverLetter);
        return mapToResponse(saved);
    }

    @Override
    public List<CoverLetterResponse> getCoverLetters(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        return coverLetterRepository.findByUserIdOrderByUpdatedAtDesc(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CoverLetterResponse getCoverLetterById(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        CoverLetter coverLetter = coverLetterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cover letter not found with ID: " + id));

        if (!coverLetter.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this cover letter");
        }

        return mapToResponse(coverLetter);
    }

    @Override
    @Transactional
    public CoverLetterResponse updateCoverLetter(Long id, CoverLetterUpdateRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        CoverLetter coverLetter = coverLetterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cover letter not found with ID: " + id));

        if (!coverLetter.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this cover letter");
        }

        Resume resume = null;
        if (request.getResumeId() != null) {
            resume = resumeRepository.findById(request.getResumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume not found with ID: " + request.getResumeId()));
            if (!resume.getUser().getId().equals(user.getId())) {
                throw new ForbiddenException("Access denied: You do not own this resume");
            }
        }

        coverLetter.setTitle(request.getTitle());
        coverLetter.setCompany(request.getCompany());
        coverLetter.setRecipient(request.getRecipient());
        coverLetter.setBody(request.getBody());
        coverLetter.setResume(resume);

        CoverLetter updated = coverLetterRepository.save(coverLetter);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCoverLetter(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        CoverLetter coverLetter = coverLetterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cover letter not found with ID: " + id));

        if (!coverLetter.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this cover letter");
        }

        coverLetterRepository.delete(coverLetter);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportCoverLetterToPdf(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        CoverLetter coverLetter = coverLetterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cover letter not found with ID: " + id));

        if (!coverLetter.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Access denied: You do not own this cover letter");
        }

        String phone = null;
        if (coverLetter.getResume() != null) {
            ResumeSection personalInfo = coverLetter.getResume().getSections().stream()
                    .filter(s -> s.getType() == SectionType.PERSONAL_INFO)
                    .findFirst()
                    .orElse(null);
            if (personalInfo != null && personalInfo.getContent() instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) personalInfo.getContent();
                if (map.get("phone") != null) {
                    phone = map.get("phone").toString();
                }
            }
        }

        Context context = new Context();
        context.setVariable("user", user);
        context.setVariable("coverLetter", coverLetter);
        context.setVariable("personalInfoPhone", phone);
        
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                .ofPattern("MMMM d, yyyy")
                .withZone(java.time.ZoneId.systemDefault());
        context.setVariable("formattedDate", formatter.format(Instant.now()));

        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\"/>\n" +
                "    <title>Cover Letter</title>\n" +
                "    <style>\n" +
                "        body { font-family: \"Georgia\", serif; margin: 50px; color: #333; line-height: 1.6; font-size: 11pt; }\n" +
                "        .date { margin-bottom: 20px; font-weight: bold; }\n" +
                "        .recipient { margin-bottom: 25px; }\n" +
                "        .subject { font-weight: bold; margin-bottom: 20px; text-transform: uppercase; }\n" +
                "        .body { text-align: justify; white-space: pre-wrap; }\n" +
                "        .signature { margin-top: 40px; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"date\" th:text=\"${formattedDate}\">August 5, 2026</div>\n" +
                "    \n" +
                "    <div class=\"recipient\">\n" +
                "        <div th:text=\"${coverLetter.recipient}\">Hiring Manager</div>\n" +
                "        <div th:text=\"${coverLetter.company}\">Company Name</div>\n" +
                "    </div>\n" +
                "    \n" +
                "    <div class=\"subject\" th:text=\"'Subject: Application for Job at ' + ${coverLetter.company}\"></div>\n" +
                "    \n" +
                "    <div class=\"body\" th:text=\"${coverLetter.body}\">Cover Letter Body</div>\n" +
                "    \n" +
                "    <div class=\"signature\">\n" +
                "        <div>Sincerely,</div>\n" +
                "        <div style=\"margin-top: 25px; font-weight: bold;\" th:text=\"${user.firstName + ' ' + user.lastName}\">John Doe</div>\n" +
                "        <div th:if=\"${personalInfoPhone != null}\" th:text=\"${personalInfoPhone}\">123-456-7890</div>\n" +
                "        <div th:text=\"${user.email}\">john.doe@example.com</div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";

        StringTemplateResolver resolver = new StringTemplateResolver();
        org.thymeleaf.spring6.SpringTemplateEngine engine = new org.thymeleaf.spring6.SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        String renderedHtml = engine.process(html, context);

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(renderedHtml);
            renderer.layout();
            renderer.createPDF(os);
            return os.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF for cover letter: " + e.getMessage(), e);
        }
    }

    private CoverLetterResponse mapToResponse(CoverLetter coverLetter) {
        return CoverLetterResponse.builder()
                .id(coverLetter.getId())
                .title(coverLetter.getTitle())
                .company(coverLetter.getCompany())
                .recipient(coverLetter.getRecipient())
                .body(coverLetter.getBody())
                .resumeId(coverLetter.getResume() != null ? coverLetter.getResume().getId() : null)
                .resumeTitle(coverLetter.getResume() != null ? coverLetter.getResume().getTitle() : null)
                .createdAt(coverLetter.getCreatedAt())
                .updatedAt(coverLetter.getUpdatedAt())
                .build();
    }
}
