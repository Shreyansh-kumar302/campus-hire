package com.campushire.repository;

import com.campushire.model.DriveRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DriveRoleRepository extends JpaRepository<DriveRole, Long> {
    List<DriveRole> findByOpenTrueOrderByCreatedAtDesc();
}
