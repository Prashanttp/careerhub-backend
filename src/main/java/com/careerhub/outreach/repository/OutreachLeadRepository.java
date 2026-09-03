package com.careerhub.outreach.repository;

import com.careerhub.outreach.entity.OutreachLead;
import com.careerhub.outreach.entity.OutreachLeadStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutreachLeadRepository extends JpaRepository<OutreachLead, Long> {

    List<OutreachLead> findByStatus(OutreachLeadStatus status);

    List<OutreachLead> findByStatusOrderByMatchScoreDesc(OutreachLeadStatus status);

    List<OutreachLead> findByCandidateProfileId(Long candidateProfileId);

    List<OutreachLead> findByCandidateProfileIdAndStatus(Long candidateProfileId, OutreachLeadStatus status);

    long countByStatus(OutreachLeadStatus status);
}
