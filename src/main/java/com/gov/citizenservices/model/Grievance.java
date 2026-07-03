package com.gov.citizenservices.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "grievance")
public class Grievance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long grievanceId;

    @ManyToOne
    @JoinColumn(name = "citizen_id", nullable = false)
    private Citizen citizen;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Subject is required")
    private String subject;

    @Column(length = 2000)
    private String description;

    private LocalDate filedDate;

    @Enumerated(EnumType.STRING)
    private GrievanceStatus grievanceStatus = GrievanceStatus.OPEN;

    private String assignedOfficer;

    private String resolutionRemarks;

    private LocalDate resolvedDate;

    @Column(name = "feedback_rating")
    private Integer feedbackRating;

    @Column(name = "feedback_comments")
    private String feedbackComments;

    @PrePersist
    protected void onCreate() {
        this.filedDate = LocalDate.now();
    }

    public enum GrievanceStatus {
        OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED
    }

    // Getters and Setters
    public Long getGrievanceId() { return grievanceId; }
    public void setGrievanceId(Long grievanceId) { this.grievanceId = grievanceId; }
    public Citizen getCitizen() { return citizen; }
    public void setCitizen(Citizen citizen) { this.citizen = citizen; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getFiledDate() { return filedDate; }
    public void setFiledDate(LocalDate filedDate) { this.filedDate = filedDate; }
    public GrievanceStatus getGrievanceStatus() { return grievanceStatus; }
    public void setGrievanceStatus(GrievanceStatus grievanceStatus) { this.grievanceStatus = grievanceStatus; }
    public String getAssignedOfficer() { return assignedOfficer; }
    public void setAssignedOfficer(String assignedOfficer) { this.assignedOfficer = assignedOfficer; }
    public String getResolutionRemarks() { return resolutionRemarks; }
    public void setResolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; }
    public LocalDate getResolvedDate() { return resolvedDate; }
    public void setResolvedDate(LocalDate resolvedDate) { this.resolvedDate = resolvedDate; }
    public Integer getFeedbackRating() { return feedbackRating; }
    public void setFeedbackRating(Integer feedbackRating) { this.feedbackRating = feedbackRating; }
    public String getFeedbackComments() { return feedbackComments; }
    public void setFeedbackComments(String feedbackComments) { this.feedbackComments = feedbackComments; }
}
