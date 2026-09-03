package com.careerhub.outreach.service;

import com.careerhub.outreach.entity.CandidateOutreachProfile;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeParserService {

    String extractTextFromPdf(MultipartFile file);

    CandidateOutreachProfile parseAndSaveProfile(Long userId, MultipartFile file);
}
