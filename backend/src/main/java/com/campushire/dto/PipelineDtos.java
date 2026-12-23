package com.campushire.dto;

import com.campushire.model.ApplicationStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Map;

public class PipelineDtos {

    public record CreateDriveRequest(
        @NotBlank String title,
        @NotBlank String companyName,
        @NotBlank String universityName,
        @NotBlank String location,
        @NotBlank String stipend,
        @NotBlank String requiredSkills
    ) {}

    public record DriveResponse(
        Long id,
        String title,
        String companyName,
        String universityName,
        String location,
        String stipend,
        String requiredSkills,
        boolean open,
        Instant createdAt
    ) {}

    public record SubmitApplicationRequest(
        @NotNull Long driveRoleId,
        @NotBlank String resumeUrl,
        String videoResumeUrl,
        @NotBlank String skillsSummary
    ) {}

    public record UpdateStageRequest(
        @NotNull ApplicationStage stage,
        String reviewerNotes
    ) {}

    public record ApplicationResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentEmail,
        String universityName,
        Long driveRoleId,
        String driveTitle,
        String companyName,
        ApplicationStage stage,
        String resumeUrl,
        String videoResumeUrl,
        String skillsSummary,
        String aiSummary,
        Integer fitScore,
        String reviewerNotes,
        Instant appliedAt,
        Instant updatedAt
    ) {}

    public record PipelineStatsResponse(
        long totalApplications,
        Map<String, Long> byStage,
        Map<String, Long> byUniversity
    ) {}
}
