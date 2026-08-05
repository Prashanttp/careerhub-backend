package com.careerhub.service;

import com.careerhub.dto.*;
import java.util.List;

public interface AiService {
    AtsScoreResponse checkAtsScore(AtsScoreRequest request);
    String tailorResume(TailorRequest request);
    String generateSummary(SummaryRequest request);
    List<String> improveBullets(BulletsRequest request);
    String generateCoverLetter(CoverLetterRequest request);
    SkillGapResponse analyzeSkillGap(SkillGapRequest request);
}
