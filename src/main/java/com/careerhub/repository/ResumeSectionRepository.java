package com.careerhub.repository;

import com.careerhub.entity.ResumeSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeSectionRepository extends JpaRepository<ResumeSection, Long> {
}
