package com.careerhub.service;

import com.careerhub.dto.*;
import com.careerhub.entity.*;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.ResumeSectionRepository;
import com.careerhub.repository.TemplateRepository;
import com.careerhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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

        // Bind sections explicitly
        for (ResumeSection section : resume.getSections()) {
            String varName = getSectionVariableName(section.getType());
            context.setVariable(varName, section);
        }

        // Process template
        StringTemplateResolver resolver = new StringTemplateResolver();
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
}
