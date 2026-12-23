package com.campushire.controller;

import com.campushire.dto.PipelineDtos.CreateDriveRequest;
import com.campushire.dto.PipelineDtos.DriveResponse;
import com.campushire.model.DriveRole;
import com.campushire.repository.DriveRoleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drives")
public class DriveController {

    private final DriveRoleRepository driveRoleRepository;

    public DriveController(DriveRoleRepository driveRoleRepository) {
        this.driveRoleRepository = driveRoleRepository;
    }

    @GetMapping
    public List<DriveResponse> listOpenDrives() {
        return driveRoleRepository.findByOpenTrueOrderByCreatedAtDesc()
            .stream()
            .map(this::toDto)
            .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RECRUITER', 'PLACEMENT_CELL')")
    public DriveResponse createDrive(@Valid @RequestBody CreateDriveRequest req) {
        DriveRole drive = driveRoleRepository.save(new DriveRole(
            req.title(),
            req.companyName(),
            req.universityName(),
            req.location(),
            req.stipend(),
            req.requiredSkills()
        ));
        return toDto(drive);
    }

    private DriveResponse toDto(DriveRole d) {
        return new DriveResponse(
            d.getId(),
            d.getTitle(),
            d.getCompanyName(),
            d.getUniversityName(),
            d.getLocation(),
            d.getStipend(),
            d.getRequiredSkills(),
            d.isOpen(),
            d.getCreatedAt()
        );
    }
}
