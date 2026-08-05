package com.careerhub.service;

import com.careerhub.dto.CoverLetterCreateRequest;
import com.careerhub.dto.CoverLetterResponse;
import com.careerhub.dto.CoverLetterUpdateRequest;

import java.util.List;

public interface CoverLetterService {
    CoverLetterResponse createCoverLetter(CoverLetterCreateRequest request, String userEmail);
    List<CoverLetterResponse> getCoverLetters(String userEmail);
    CoverLetterResponse getCoverLetterById(Long id, String userEmail);
    CoverLetterResponse updateCoverLetter(Long id, CoverLetterUpdateRequest request, String userEmail);
    void deleteCoverLetter(Long id, String userEmail);
    byte[] exportCoverLetterToPdf(Long id, String userEmail);
}
