package com.careerhub.outreach.repository;

import com.careerhub.entity.User;
import com.careerhub.outreach.entity.CandidateOutreachProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateOutreachProfileRepository extends JpaRepository<CandidateOutreachProfile, Long> {

    @Query("SELECT c FROM CandidateOutreachProfile c WHERE c.user.id = :userId")
    Optional<CandidateOutreachProfile> findByUserId(@Param("userId") Long userId);

    Optional<CandidateOutreachProfile> findByUser(User user);
}
