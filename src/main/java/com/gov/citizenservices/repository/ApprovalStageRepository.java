package com.gov.citizenservices.repository;

import com.gov.citizenservices.model.ApprovalStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApprovalStageRepository extends JpaRepository<ApprovalStage, Long> {
    List<ApprovalStage> findByServiceRequestRequestId(Long requestId);
    List<ApprovalStage> findByStageStatus(ApprovalStage.StageStatus status);
    List<ApprovalStage> findByApproverName(String approverName);
}
