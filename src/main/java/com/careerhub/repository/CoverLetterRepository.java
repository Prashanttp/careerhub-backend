package com.careerhub.repository;

import com.careerhub.entity.CoverLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CoverLetterRepository extends JpaRepository<CoverLetter, Long> {
    List<CoverLetter> findByUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<CoverLetter> findByIdAndUserId(Long id, Long userId);
}
