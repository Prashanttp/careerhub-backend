package com.careerhub.repository;

import com.careerhub.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("SELECT j FROM Job j WHERE " +
           "(:search IS NULL OR " +
           " LOWER(j.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(j.company) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(j.location) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Job> searchJobs(@Param("search") String search);
}
