package com.careerhub.outreach.service;

import com.careerhub.outreach.entity.OutreachMessage;

public interface PitchGeneratorService {

    OutreachMessage generatePitchForLead(Long leadId, Long profileId);
}
