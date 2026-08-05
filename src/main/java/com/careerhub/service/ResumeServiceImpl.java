package com.careerhub.service;

import com.careerhub.dto.*;
import com.careerhub.entity.*;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.ResumeSectionRepository;
import com.careerhub.repository.TemplateRepository;
import com.careerhub.repository.UserRepository;
import com.careerhub.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.StringTemplateResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeSectionRepository resumeSectionRepository;
    private final TemplateRepository templateRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ResumeResponse createResume(ResumeRequest request) {
        User currentUser = getCurrentUser();
        Template template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + request.getTemplateId()));

        Resume resume = Resume.builder()
                .user(currentUser)
                .title(request.getTitle())
                .template(template)
                .build();

        Resume savedResume = resumeRepository.save(resume);
        return mapToResumeResponse(savedResume);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeResponse> getAllResumes() {
        User currentUser = getCurrentUser();
        List<Resume> resumes = resumeRepository.findByUserIdOrderByUpdatedAtDesc(currentUser.getId());
        return resumes.stream().map(this::mapToResumeResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getResume(Long id) {
        Resume resume = getValidatedResume(id);
        return mapToResumeResponse(resume);
    }

    @Override
    @Transactional
    public ResumeResponse updateResume(Long id, ResumeRequest request) {
        Resume resume = getValidatedResume(id);
        Template template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + request.getTemplateId()));

        resume.setTitle(request.getTitle());
        resume.setTemplate(template);

        Resume updatedResume = resumeRepository.save(resume);
        return mapToResumeResponse(updatedResume);
    }

    @Override
    @Transactional
    public void deleteResume(Long id) {
        Resume resume = getValidatedResume(id);
        resumeRepository.delete(resume);
    }

    @Override
    @Transactional
    public ResumeSectionResponse addSection(Long resumeId, ResumeSectionRequest request) {
        Resume resume = getValidatedResume(resumeId);

        SectionType type;
        try {
            type = SectionType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid section type: " + request.getType());
        }

        ResumeSection section = ResumeSection.builder()
                .resume(resume)
                .type(type)
                .content(request.getContent())
                .displayOrder(request.getDisplayOrder())
                .build();

        ResumeSection savedSection = resumeSectionRepository.save(section);
        resume.getSections().add(savedSection);
        resumeRepository.save(resume); // Update updated_at of resume

        return mapToSectionResponse(savedSection);
    }

    @Override
    @Transactional
    public ResumeSectionResponse updateSection(Long resumeId, Long sectionId, ResumeSectionRequest request) {
        Resume resume = getValidatedResume(resumeId);
        ResumeSection section = resumeSectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with ID: " + sectionId));

        if (!section.getResume().getId().equals(resumeId)) {
            throw new IllegalArgumentException("Section does not belong to this resume");
        }

        SectionType type;
        try {
            type = SectionType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid section type: " + request.getType());
        }

        section.setType(type);
        section.setContent(request.getContent());
        section.setDisplayOrder(request.getDisplayOrder());

        ResumeSection savedSection = resumeSectionRepository.save(section);
        resumeRepository.save(resume); // Update updated_at of resume

        return mapToSectionResponse(savedSection);
    }

    @Override
    @Transactional
    public void deleteSection(Long resumeId, Long sectionId) {
        Resume resume = getValidatedResume(resumeId);
        ResumeSection section = resumeSectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with ID: " + sectionId));

        if (!section.getResume().getId().equals(resumeId)) {
            throw new IllegalArgumentException("Section does not belong to this resume");
        }

        resume.getSections().remove(section);
        resumeSectionRepository.delete(section);
        resumeRepository.save(resume); // Update updated_at of resume
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportResumeToPdf(Long id) {
        Resume resume = getValidatedResume(id);
        Template template = resume.getTemplate();
        String htmlContent = template.getHtmlContent();

        Context context = new Context();
        context.setVariable("user", resume.getUser());
        context.setVariable("resume", resume);

        if (resume.getPhotoBytes() != null) {
            String base64 = Base64.getEncoder().encodeToString(resume.getPhotoBytes());
            context.setVariable("photoBase64", "data:" + resume.getPhotoContentType() + ";base64," + base64);
        }

        // Bind sections explicitly
        for (ResumeSection section : resume.getSections()) {
            String varName = getSectionVariableName(section.getType());
            context.setVariable(varName, section);
        }

        // Process template
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setTemplateMode(org.thymeleaf.templatemode.TemplateMode.HTML);
        org.thymeleaf.spring6.SpringTemplateEngine engine = new org.thymeleaf.spring6.SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        String renderedHtml = engine.process(htmlContent, context);

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(renderedHtml);
            renderer.layout();
            renderer.createPDF(os);
            return os.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF for resume " + id + ": " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TemplateResponse> getAllTemplates() {
        return templateRepository.findAll().stream()
                .map(this::mapToTemplateResponse)
                .collect(Collectors.toList());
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

    private String getSectionVariableName(SectionType type) {
        switch (type) {
            case PROFILE: return "profileSection";
            case EDUCATION: return "educationSection";
            case EXPERIENCE: return "experienceSection";
            case PROJECTS: return "projectsSection";
            case SKILLS: return "skillsSection";
            case ACHIEVEMENTS: return "achievementsSection";
            case PERSONAL_INFO: return "personalInfoSection";
            case CERTIFICATIONS: return "certificationsSection";
            default: return type.name().toLowerCase() + "Section";
        }
    }

    private ResumeResponse mapToResumeResponse(Resume resume) {
        return ResumeResponse.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .templateId(resume.getTemplate().getId())
                .templateName(resume.getTemplate().getName())
                .sections(resume.getSections().stream()
                        .map(this::mapToSectionResponse)
                        .collect(Collectors.toList()))
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }

    private ResumeSectionResponse mapToSectionResponse(ResumeSection section) {
        return ResumeSectionResponse.builder()
                .id(section.getId())
                .type(section.getType().name())
                .content(section.getContent())
                .displayOrder(section.getDisplayOrder())
                .build();
    }

    private TemplateResponse mapToTemplateResponse(Template template) {
        return TemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .htmlContent(template.getHtmlContent())
                .build();
    }

    @Override
    @Transactional
    public ResumeResponse uploadPhoto(Long id, byte[] photoBytes, String contentType) {
        Resume resume = getValidatedResume(id);
        User user = resume.getUser();

        resume.setPhotoBytes(photoBytes);
        resume.setPhotoContentType(contentType);

        // Find or create PERSONAL_INFO section
        ResumeSection personalInfoSection = resume.getSections().stream()
                .filter(s -> s.getType() == SectionType.PERSONAL_INFO)
                .findFirst()
                .orElse(null);

        if (personalInfoSection == null) {
            Map<String, Object> content = new HashMap<>();
            content.put("fullName", user.getFirstName() + " " + user.getLastName());
            content.put("title", "");
            content.put("email", user.getEmail());
            content.put("phone", null);
            content.put("location", null);
            content.put("linkedinUrl", "");
            content.put("githubUrl", "");
            content.put("portfolioUrl", "");
            content.put("leetcodeUrl", "");
            content.put("photoUrl", "/api/v1/resumes/" + id + "/photo");

            personalInfoSection = ResumeSection.builder()
                    .resume(resume)
                    .type(SectionType.PERSONAL_INFO)
                    .content(content)
                    .displayOrder(0)
                    .build();
            resume.getSections().add(personalInfoSection);
        } else {
            Map<String, Object> content;
            if (personalInfoSection.getContent() instanceof Map) {
                content = new HashMap<>((Map<String, Object>) personalInfoSection.getContent());
            } else {
                content = new HashMap<>();
            }
            content.put("photoUrl", "/api/v1/resumes/" + id + "/photo");
            personalInfoSection.setContent(content);
        }

        Resume savedResume = resumeRepository.save(resume);
        return mapToResumeResponse(savedResume);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getPhotoBytes(Long id) {
        Resume resume = getValidatedResume(id);
        if (resume.getPhotoBytes() == null) {
            throw new ResourceNotFoundException("Photo not found for resume ID: " + id);
        }
        return resume.getPhotoBytes();
    }

    @Override
    @Transactional(readOnly = true)
    public String getPhotoContentType(Long id) {
        Resume resume = getValidatedResume(id);
        if (resume.getPhotoContentType() == null) {
            throw new ResourceNotFoundException("Photo not found for resume ID: " + id);
        }
        return resume.getPhotoContentType();
    }
}
