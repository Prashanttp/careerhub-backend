package com.careerhub.service;

import com.careerhub.dto.JobMatchResponse;
import com.careerhub.dto.JobResponse;
import com.careerhub.entity.*;
import com.careerhub.exception.ForbiddenException;
import com.careerhub.exception.ResourceNotFoundException;
import com.careerhub.repository.JobRepository;
import com.careerhub.repository.ResumeRepository;
import com.careerhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobServiceImpl jobService;

    private User user;
    private User otherUser;
    private Resume resume;
    private Job job1;
    private Job job2;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash("hashed")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.ROLE_USER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .email("other@example.com")
                .build();

        resume = Resume.builder()
                .id(100L)
                .user(user)
                .title("Software Resume")
                .sections(new ArrayList<>())
                .build();

        // Add skills section
        ResumeSection skillsSection = ResumeSection.builder()
                .id(200L)
                .resume(resume)
                .type(SectionType.SKILLS)
                .content(Map.of("skills", List.of("Java", "Spring Boot", "Git")))
                .displayOrder(1)
                .build();
        resume.getSections().add(skillsSection);

        job1 = Job.builder()
                .id(10L)
                .title("Backend Developer")
                .company("Google")
                .location("Mountain View")
                .description("Search Backend")
                .requirements("Java/Spring expertise")
                .skills(List.of("Java", "Spring Boot", "Kubernetes"))
                .salary("$150,000")
                .build();

        job2 = Job.builder()
                .id(20L)
                .title("Frontend Developer")
                .company("Meta")
                .location("Menlo Park")
                .description("React Frontend")
                .requirements("React/TypeScript expertise")
                .skills(List.of("React", "TypeScript", "CSS"))
                .salary("$160,000")
                .build();
    }

    @Test
    void testSearchJobs() {
        when(jobRepository.searchJobs("Backend")).thenReturn(List.of(job1));

        List<JobResponse> results = jobService.searchJobs("Backend");
        assertEquals(1, results.size());
        assertEquals("Backend Developer", results.get(0).getTitle());
    }

    @Test
    void testGetJobByIdSuccess() {
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job1));

        JobResponse result = jobService.getJobById(10L);
        assertNotNull(result);
        assertEquals("Google", result.getCompany());
    }

    @Test
    void testGetJobByIdNotFound() {
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> jobService.getJobById(99L));
    }

    @Test
    void testGetMatchingJobsForResumeSuccess() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));
        when(jobRepository.findAll()).thenReturn(List.of(job1, job2));

        List<JobMatchResponse> results = jobService.getMatchingJobsForResume(100L, "test@example.com");

        assertNotNull(results);
        assertEquals(2, results.size());

        // First result should be job1 (highest match score)
        assertEquals(job1.getId(), results.get(0).getJob().getId());
        // Job 1 has: "Java", "Spring Boot", "Kubernetes". Resume has "Java", "Spring Boot", "Git".
        // Match should be 2 out of 3 -> 67%
        assertEquals(67, results.get(0).getMatchPercentage());
        assertTrue(results.get(0).getMatchedSkills().contains("Java"));
        assertTrue(results.get(0).getMatchedSkills().contains("Spring Boot"));
        assertFalse(results.get(0).getMatchedSkills().contains("Kubernetes"));

        // Second result should be job2 (0% match score)
        assertEquals(job2.getId(), results.get(1).getJob().getId());
        assertEquals(0, results.get(1).getMatchPercentage());
    }

    @Test
    void testGetMatchingJobsForResumeForbidden() {
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));
        when(resumeRepository.findById(100L)).thenReturn(Optional.of(resume));

        assertThrows(ForbiddenException.class, () ->
                jobService.getMatchingJobsForResume(100L, "other@example.com"));
    }
}
