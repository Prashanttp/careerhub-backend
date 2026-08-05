package com.careerhub.repository;

import com.careerhub.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserIdOrderByAppliedAtDesc(Long userId);
    Optional<Application> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndJobId(Long userId, Long jobId);
}
