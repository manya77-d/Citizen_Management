package com.gov.citizenservices.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "approval_stage")
public class ApprovalStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long stageId;

    @ManyToOne
    @JoinColumn(name = "request_id", nullable = false)
    private ServiceRequest serviceRequest;

    private String department;

    private String approverName;

    private LocalDate actionDate;

    @Enumerated(EnumType.STRING)
    private StageStatus stageStatus = StageStatus.PENDING;

    private String remarks;

    private Integer stageOrder;

    public enum StageStatus {
        PENDING, APPROVED, REJECTED, ESCALATED
    }

    // Getters and Setters
    public Long getStageId() { return stageId; }
    public void setStageId(Long stageId) { this.stageId = stageId; }
    public ServiceRequest getServiceRequest() { return serviceRequest; }
    public void setServiceRequest(ServiceRequest serviceRequest) { this.serviceRequest = serviceRequest; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getApproverName() { return approverName; }
    public void setApproverName(String approverName) { this.approverName = approverName; }
    public LocalDate getActionDate() { return actionDate; }
    public void setActionDate(LocalDate actionDate) { this.actionDate = actionDate; }
    public StageStatus getStageStatus() { return stageStatus; }
    public void setStageStatus(StageStatus stageStatus) { this.stageStatus = stageStatus; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Integer getStageOrder() { return stageOrder; }
    public void setStageOrder(Integer stageOrder) { this.stageOrder = stageOrder; }
}
