package com.careerhub.outreach.entity;

import com.careerhub.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "candidate_outreach_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateOutreachProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "raw_resume_text", columnDefinition = "TEXT")
    private String rawResumeText;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "candidate_outreach_profile_skills",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "skill")
    @Builder.Default
    private List<String> extractedSkills = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "candidate_outreach_profile_target_titles",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "target_title")
    @Builder.Default
    private List<String> targetTitles = new ArrayList<>();

    @Column(name = "resume_file_path")
    private String resumeFilePath;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Long getUserId() {
        return user != null ? user.getId() : null;
    }
}
