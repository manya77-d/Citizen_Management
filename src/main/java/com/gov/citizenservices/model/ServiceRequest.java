package com.gov.citizenservices.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "service_request")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne
    @JoinColumn(name = "citizen_id", nullable = false)
    private Citizen citizen;

    @NotBlank(message = "Service type is required")
    private String serviceType;

    private LocalDate submissionDate;

    @Column(length = 1000)
    private String supportingDocuments;

    @Column(length = 500)
    private String remarks;

    @Enumerated(EnumType.STRING)
    private RequestStatus requestStatus = RequestStatus.SUBMITTED;

    private String assignedOfficer;

    private LocalDate expectedCompletionDate;

    private LocalDate completionDate;

    @OneToMany(mappedBy = "serviceRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApprovalStage> approvalStages;

    @PrePersist
    protected void onCreate() {
        this.submissionDate = LocalDate.now();
        this.expectedCompletionDate = LocalDate.now().plusDays(30);
    }

    public enum RequestStatus {
        SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED
    }

    // Getters and Setters
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public Citizen getCitizen() { return citizen; }
    public void setCitizen(Citizen citizen) { this.citizen = citizen; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public LocalDate getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDate submissionDate) { this.submissionDate = submissionDate; }
    public String getSupportingDocuments() { return supportingDocuments; }
    public void setSupportingDocuments(String supportingDocuments) { this.supportingDocuments = supportingDocuments; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public RequestStatus getRequestStatus() { return requestStatus; }
    public void setRequestStatus(RequestStatus requestStatus) { this.requestStatus = requestStatus; }
    public String getAssignedOfficer() { return assignedOfficer; }
    public void setAssignedOfficer(String assignedOfficer) { this.assignedOfficer = assignedOfficer; }
    public LocalDate getExpectedCompletionDate() { return expectedCompletionDate; }
    public void setExpectedCompletionDate(LocalDate expectedCompletionDate) { this.expectedCompletionDate = expectedCompletionDate; }
    public LocalDate getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }
    public List<ApprovalStage> getApprovalStages() { return approvalStages; }
    public void setApprovalStages(List<ApprovalStage> approvalStages) { this.approvalStages = approvalStages; }
}
