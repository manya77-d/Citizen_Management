package com.gov.citizenservices.service;

import com.gov.citizenservices.model.*;
import com.gov.citizenservices.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WorkflowService {

    @Autowired private ApprovalStageRepository approvalStageRepository;
    @Autowired private ServiceRequestRepository serviceRequestRepository;

    public ApprovalStage approveStage(Long stageId, String approverName, String remarks) {
        ApprovalStage stage = approvalStageRepository.findById(stageId)
            .orElseThrow(() -> new RuntimeException("Stage not found: " + stageId));
        stage.setStageStatus(ApprovalStage.StageStatus.APPROVED);
        stage.setApproverName(approverName);
        stage.setActionDate(LocalDate.now());
        if (remarks != null) stage.setRemarks(remarks);
        ServiceRequest req = stage.getServiceRequest();
        req.setRequestStatus(ServiceRequest.RequestStatus.APPROVED);
        serviceRequestRepository.save(req);
        return approvalStageRepository.save(stage);
    }

    public ApprovalStage rejectStage(Long stageId, String approverName, String remarks) {
        ApprovalStage stage = approvalStageRepository.findById(stageId)
            .orElseThrow(() -> new RuntimeException("Stage not found: " + stageId));
        stage.setStageStatus(ApprovalStage.StageStatus.REJECTED);
        stage.setApproverName(approverName);
        stage.setActionDate(LocalDate.now());
        if (remarks != null) stage.setRemarks(remarks);
        ServiceRequest req = stage.getServiceRequest();
        req.setRequestStatus(ServiceRequest.RequestStatus.REJECTED);
        serviceRequestRepository.save(req);
        return approvalStageRepository.save(stage);
    }

    public ApprovalStage escalateStage(Long stageId, String reason) {
        ApprovalStage stage = approvalStageRepository.findById(stageId)
            .orElseThrow(() -> new RuntimeException("Stage not found: " + stageId));
        stage.setStageStatus(ApprovalStage.StageStatus.ESCALATED);
        stage.setRemarks(reason);
        stage.setActionDate(LocalDate.now());
        return approvalStageRepository.save(stage);
    }

    public ApprovalStage routeForApproval(Long requestId, String department) {
        ServiceRequest req = serviceRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found: " + requestId));
        ApprovalStage stage = new ApprovalStage();
        stage.setServiceRequest(req);
        stage.setDepartment(department);
        stage.setStageStatus(ApprovalStage.StageStatus.PENDING);
        req.setRequestStatus(ServiceRequest.RequestStatus.UNDER_REVIEW);
        serviceRequestRepository.save(req);
        return approvalStageRepository.save(stage);
    }

    public List<ApprovalStage> getStagesForRequest(Long requestId) {
        return approvalStageRepository.findByServiceRequestRequestId(requestId);
    }

    public List<ApprovalStage> getPendingStages() {
        return approvalStageRepository.findByStageStatus(ApprovalStage.StageStatus.PENDING);
    }

    public List<ApprovalStage> getAllStages() {
        return approvalStageRepository.findAll();
    }

    public Optional<ApprovalStage> getById(Long id) {
        return approvalStageRepository.findById(id);
    }
}
