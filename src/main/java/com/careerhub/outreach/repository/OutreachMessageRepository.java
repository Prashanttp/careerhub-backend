package com.careerhub.outreach.repository;

import com.careerhub.outreach.entity.OutreachMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface OutreachMessageRepository extends JpaRepository<OutreachMessage, Long> {

    Optional<OutreachMessage> findByOutreachLeadId(Long outreachLeadId);

    List<OutreachMessage> findByGmailMessageIdNotNull();

    long countBySentTimestampGreaterThanEqual(Instant since);
}
