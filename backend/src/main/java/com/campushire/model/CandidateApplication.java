package com.campushire.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "candidate_applications",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "drive_role_id"})
)
public class CandidateApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drive_role_id", nullable = false)
    private DriveRole driveRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStage stage = ApplicationStage.APPLIED;

    @Column(nullable = false)
    private String resumeUrl;

    private String videoResumeUrl;

    @Column(nullable = false, length = 1500)
    private String skillsSummary;

    @Column(length = 2000)
    private String aiSummary;

    private Integer fitScore;

    @Column(length = 1000)
    private String reviewerNotes;

    @Column(nullable = false, updatable = false)
    private Instant appliedAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public DriveRole getDriveRole() { return driveRole; }
    public void setDriveRole(DriveRole driveRole) { this.driveRole = driveRole; }
    public ApplicationStage getStage() { return stage; }
    public void setStage(ApplicationStage stage) { this.stage = stage; }
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
    public String getVideoResumeUrl() { return videoResumeUrl; }
    public void setVideoResumeUrl(String videoResumeUrl) { this.videoResumeUrl = videoResumeUrl; }
    public String getSkillsSummary() { return skillsSummary; }
    public void setSkillsSummary(String skillsSummary) { this.skillsSummary = skillsSummary; }
    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }
    public Integer getFitScore() { return fitScore; }
    public void setFitScore(Integer fitScore) { this.fitScore = fitScore; }
    public String getReviewerNotes() { return reviewerNotes; }
    public void setReviewerNotes(String reviewerNotes) { this.reviewerNotes = reviewerNotes; }
    public Instant getAppliedAt() { return appliedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
