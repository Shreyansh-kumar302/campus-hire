package com.campushire.controller;

import com.campushire.dto.PipelineDtos.*;
import com.campushire.model.*;
import com.campushire.repository.CandidateApplicationRepository;
import com.campushire.repository.DriveRoleRepository;
import com.campushire.service.ResumeScreeningService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final CandidateApplicationRepository applicationRepository;
    private final DriveRoleRepository driveRoleRepository;
    private final ResumeScreeningService screeningService;

    public ApplicationController(
        CandidateApplicationRepository applicationRepository,
        DriveRoleRepository driveRoleRepository,
        ResumeScreeningService screeningService
    ) {
        this.applicationRepository = applicationRepository;
        this.driveRoleRepository = driveRoleRepository;
        this.screeningService = screeningService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('STUDENT')")
    public ApplicationResponse submitApplication(
        @AuthenticationPrincipal User student,
        @Valid @RequestBody SubmitApplicationRequest req
    ) {
        DriveRole drive = driveRoleRepository.findById(req.driveRoleId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Drive role not found"));

        if (applicationRepository.existsByStudentIdAndDriveRoleId(student.getId(), drive.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied to this drive");
        }

        var screening = screeningService.screenCandidate(
            drive.getRequiredSkills(),
            req.skillsSummary(),
            drive.getTitle()
        );

        CandidateApplication app = new CandidateApplication();
        app.setStudent(student);
        app.setDriveRole(drive);
        app.setResumeUrl(req.resumeUrl());
        app.setVideoResumeUrl(req.videoResumeUrl());
        app.setSkillsSummary(req.skillsSummary());
        app.setFitScore(screening.fitScore());
        app.setAiSummary(screening.summary());
        app.setStage(ApplicationStage.APPLIED);

        return toDto(applicationRepository.save(app));
    }

    @GetMapping
    public List<ApplicationResponse> listApplications(
        @AuthenticationPrincipal User user,
        @RequestParam(required = false) String university,
        @RequestParam(required = false) Long driveRoleId,
        @RequestParam(required = false) ApplicationStage stage
    ) {
        List<CandidateApplication> list = user.getRole() == Role.STUDENT
            ? applicationRepository.findByStudentIdWithDetails(user.getId())
            : applicationRepository.findPipelineFiltered(
                university != null && university.isBlank() ? null : university,
                driveRoleId,
                stage
            );

        return list.stream().map(this::toDto).toList();
    }

    @PatchMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('RECRUITER', 'PLACEMENT_CELL')")
    public ApplicationResponse updateStage(
        @PathVariable Long id,
        @Valid @RequestBody UpdateStageRequest req
    ) {
        CandidateApplication app = applicationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));

        app.setStage(req.stage());
        if (req.reviewerNotes() != null) {
            app.setReviewerNotes(req.reviewerNotes());
        }
        return toDto(applicationRepository.save(app));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('RECRUITER', 'PLACEMENT_CELL')")
    public PipelineStatsResponse getStats() {
        List<CandidateApplication> all = applicationRepository.findPipelineFiltered(null, null, null);
        Map<String, Long> byStage = new LinkedHashMap<>();
        for (ApplicationStage s : ApplicationStage.values()) {
            byStage.put(s.name(), 0L);
        }
        Map<String, Long> byUniversity = new LinkedHashMap<>();

        for (CandidateApplication app : all) {
            byStage.merge(app.getStage().name(), 1L, Long::sum);
            byUniversity.merge(app.getStudent().getUniversityName(), 1L, Long::sum);
        }

        return new PipelineStatsResponse(all.size(), byStage, byUniversity);
    }

    private ApplicationResponse toDto(CandidateApplication a) {
        return new ApplicationResponse(
            a.getId(),
            a.getStudent().getId(),
            a.getStudent().getName(),
            a.getStudent().getEmail(),
            a.getStudent().getUniversityName(),
            a.getDriveRole().getId(),
            a.getDriveRole().getTitle(),
            a.getDriveRole().getCompanyName(),
            a.getStage(),
            a.getResumeUrl(),
            a.getVideoResumeUrl(),
            a.getSkillsSummary(),
            a.getAiSummary(),
            a.getFitScore(),
            a.getReviewerNotes(),
            a.getAppliedAt(),
            a.getUpdatedAt()
        );
    }
}
