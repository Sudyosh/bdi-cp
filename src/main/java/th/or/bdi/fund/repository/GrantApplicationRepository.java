package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus.SubmitDocumentStatus;
import th.or.bdi.fund.entity.GrantApplicationJpa;

@Repository
public interface GrantApplicationRepository
                extends JpaRepository<GrantApplicationJpa, Long>, JpaSpecificationExecutor<GrantApplicationJpa> {

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId")
        List<GrantApplicationJpa> findByProjectId(@Param("projectId") Integer projectId);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.user.id = :userId")
        List<GrantApplicationJpa> findByUserId(@Param("userId") Long userId);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.user.id = :userId " +
                        "AND (:projectId IS NULL OR ga.project.id = :projectId) " +
                        "AND (:status IS NULL OR ga.applicationStatus = :status) " +
                        "AND ga.submitDocumentStatus IS NULL " +
                        "AND ga.isDeleted = false")
        Page<GrantApplicationJpa> findGrantTrackingRegisteredByUserIdAndFilters(
                        @Param("userId") Long userId,
                        @Param("projectId") Integer projectId,
                        @Param("status") ApplicationStatus.Status status,
                        Pageable pageable);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.id = :grantApplicationId AND ga.user.id = :userId AND ga.isDeleted = false")
        Optional<GrantApplicationJpa> findByIdAndUserId(@Param("grantApplicationId") Long grantApplicationId,
                        @Param("userId") Long userId);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId AND ga.user.id = :userId AND ga.isDeleted = false")
        Optional<GrantApplicationJpa> findByProject_IdAndUserId(@Param("projectId") Integer projectId,
                        @Param("userId") Long userId);

        @Query(value = """
                        SELECT CONCAT(
                            SUBSTRING_INDEX(MAX(application_code), '-', 3), '-',  -- ใช้ MAX() ครอบ
                            LPAD(
                                MAX(CAST(SUBSTRING_INDEX(application_code, '-', -1) AS UNSIGNED)) + 1,
                                3, '0'
                            )
                        )
                        FROM fund_grant_applications ga
                        LEFT JOIN fund_projects p ON ga.project_id = p.id
                        WHERE p.project_code = :projectCode
                        """, nativeQuery = true)
        Optional<String> findMaxApplicationCodeByProjectCode(@Param("projectCode") String projectCode);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId AND ga.isDeleted = false")
        long countByProjectIdAndIsDeletedFalse(@Param("projectId") Integer projectId);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId AND ga.applicationStatus = :status")
        long countByProjectIdAndStatus(@Param("projectId") Integer projectId,
                        @Param("status") ApplicationStatus.Status status);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.user.id = :userId " +
                        " AND ga.approvalDocument IS NOT NULL AND ga.confirmApproveDocument = true")
        Page<GrantApplicationJpa> findByUserIdAndApprovalDocumentNotNullAndComfirmApproveIsTrue(
                        @Param("userId") Long userId,
                        Pageable pageable);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.user.id = :userId " +
                        " AND ga.approvalDocument IS NOT NULL AND ga.confirmApproveDocument = true " +
                        " AND ga.submitDocumentStatus IN :submitDocumentStatus")
        Page<GrantApplicationJpa> findByUserIdAndSubmitDocumentStatusIn(
                        @Param("userId") Long userId,
                        @Param("submitDocumentStatus") List<SubmitDocumentStatus> submitDocumentStatus,
                        Pageable pageable);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId and ga.approvalDocument IS NOT NULL AND ga.applicationStatus != 'CONFIRM_WITHDRAWAL' AND ga.isDeleted = false")
        List<GrantApplicationJpa> findByProjectIdAndApprovalDocumentNotNullAndConfirmWithdrawal(
                        @Param("projectId") Integer projectId);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga " +
                        " WHERE ga.user.id = :userId " +
                        " AND ga.submitDocumentStatus IS NULL")
        int countRegistered(@Param("userId") Long userId);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga " +
                        " WHERE ga.user.id = :userId " +
                        " AND (ga.applicationStatus = 'RETURNED_FOR_REVISION' " +
                        "       OR ga.applicationStatus = 'INCONSISTENT_ATTRIBUTES') " +
                        " AND ga.submitDocumentStatus IS NULL " +
                        "AND ga.isDeleted = false")
        int countByStatusActionRequiredAndSubmitDocumentStatusIsNull(@Param("userId") Long userId);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga " +
                        " WHERE ga.user.id = :userId " +
                        " AND ga.submitDocumentStatus IS NOT NULL AND ga.isDeleted = false")
        int countFundedAndDocumentVerify(@Param("userId") Long userId);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga " +
                        " WHERE ga.user.id = :userId " +
                        " AND (ga.submitDocumentStatus = 'RETURNED_FOR_REVISION' ) " +
                        " AND ga.isDeleted = false")
        int countFundedAndDocumentVerifyStatusReturnForRevision(@Param("userId") Long userId);

        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.isDeleted = false")
        Page<GrantApplicationJpa> findAllNotDeleted(Pageable pageable);

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.isDeleted = false")
        long countAllNotDeleted();

        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.contractStatus = :contractStatus AND ga.isDeleted = false")
        long countByContractStatus(@Param("contractStatus") ProjectStatus.ContractStatus contractStatus);

        /**
         * ค้นหารายชื่อผู้ผ่านคัดเลือกของโครงการ
         * กรองเฉพาะผู้ที่ผ่านการคัดเลือก (มี approvalDocument และ confirmApproveDocument = true)
         */
        @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId " +
                        "AND ga.approvalDocument IS NOT NULL " +
                        "AND ga.confirmApproveDocument = true " +
                        "AND ga.isDeleted = false " +
                        "AND (:keyword IS NULL OR :keyword = '' OR " +
                        "LOWER(ga.user.displayName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(ga.company.companyNameTh) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(ga.company.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                        "AND (:submitDocumentStatus IS NULL OR ga.submitDocumentStatus = :submitDocumentStatus)")
        Page<GrantApplicationJpa> findSelectedCandidatesByProjectId(
                        @Param("projectId") Integer projectId,
                        @Param("keyword") String keyword,
                        @Param("submitDocumentStatus") ApplicationStatus.SubmitDocumentStatus submitDocumentStatus,
                        Pageable pageable);

        /**
         * นับจำนวนผู้ผ่านคัดเลือกทั้งหมดของโครงการ
         */
        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId " +
                        "AND ga.approvalDocument IS NOT NULL " +
                        "AND ga.confirmApproveDocument = true " +
                        "AND ga.isDeleted = false")
        long countSelectedCandidatesByProjectId(@Param("projectId") Integer projectId);

        /**
         * นับจำนวนผู้ผ่านคัดเลือกตาม submitDocumentStatus
         */
        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId " +
                        "AND ga.approvalDocument IS NOT NULL " +
                        "AND ga.confirmApproveDocument = true " +
                        "AND ga.isDeleted = false " +
                        "AND ga.submitDocumentStatus = :submitDocumentStatus")
        long countSelectedCandidatesByProjectIdAndStatus(
                        @Param("projectId") Integer projectId,
                        @Param("submitDocumentStatus") ApplicationStatus.SubmitDocumentStatus submitDocumentStatus);

        /**
         * นับจำนวนผู้ผ่านคัดเลือกที่ยังไม่มี submitDocumentStatus (รอเอกสาร)
         */
        @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId " +
                        "AND ga.approvalDocument IS NOT NULL " +
                        "AND ga.confirmApproveDocument = true " +
                        "AND ga.isDeleted = false " +
                        "AND ga.submitDocumentStatus IS NULL")
        long countSelectedCandidatesPendingDocument(@Param("projectId") Integer projectId);

        /**
         * ดึง submitDocumentStatus ทั้งหมดของผู้ผ่านคัดเลือกในโครงการ
         * ใช้สำหรับคำนวณ ContractStatus ของโครงการ
         */
        @Query("SELECT ga.submitDocumentStatus FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId " +
                        "AND ga.approvalDocument IS NOT NULL " +
                        "AND ga.confirmApproveDocument = true " +
                        "AND ga.isDeleted = false")
        List<ApplicationStatus.SubmitDocumentStatus> findSubmitDocumentStatusesByProjectId(
                        @Param("projectId") Integer projectId);
}
