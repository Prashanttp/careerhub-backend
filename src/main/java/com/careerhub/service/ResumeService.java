package com.careerhub.service;

import com.careerhub.dto.*;

import java.util.List;

public interface ResumeService {
    ResumeResponse createResume(ResumeRequest request);
    List<ResumeResponse> getAllResumes();
    ResumeResponse getResume(Long id);
    ResumeResponse updateResume(Long id, ResumeRequest request);
    void deleteResume(Long id);

    ResumeSectionResponse addSection(Long resumeId, ResumeSectionRequest request);
    ResumeSectionResponse updateSection(Long resumeId, Long sectionId, ResumeSectionRequest request);
    void deleteSection(Long resumeId, Long sectionId);

    byte[] exportResumeToPdf(Long id);

    List<TemplateResponse> getAllTemplates();

    ResumeResponse uploadPhoto(Long id, byte[] photoBytes, String contentType);
    byte[] getPhotoBytes(Long id);
    String getPhotoContentType(Long id);
}
