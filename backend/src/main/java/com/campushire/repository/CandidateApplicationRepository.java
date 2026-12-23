package com.campushire.repository;

import com.campushire.model.ApplicationStage;
import com.campushire.model.CandidateApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CandidateApplicationRepository extends JpaRepository<CandidateApplication, Long> {

    @Query("""
        SELECT a FROM CandidateApplication a
        JOIN FETCH a.student s
        JOIN FETCH a.driveRole d
        WHERE s.id = :studentId
        ORDER BY a.appliedAt DESC
        """)
    List<CandidateApplication> findByStudentIdWithDetails(@Param("studentId") Long studentId);

    @Query("""
        SELECT a FROM CandidateApplication a
        JOIN FETCH a.student s
        JOIN FETCH a.driveRole d
        WHERE (:university IS NULL OR LOWER(s.universityName) LIKE LOWER(CONCAT('%', :university, '%')))
          AND (:driveRoleId IS NULL OR d.id = :driveRoleId)
          AND (:stage IS NULL OR a.stage = :stage)
        ORDER BY a.appliedAt DESC
        """)
    List<CandidateApplication> findPipelineFiltered(
        @Param("university") String university,
        @Param("driveRoleId") Long driveRoleId,
        @Param("stage") ApplicationStage stage
    );

    boolean existsByStudentIdAndDriveRoleId(Long studentId, Long driveRoleId);
}
