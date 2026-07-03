package com.gov.citizenservices.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "citizen")
public class Citizen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long citizenId;

    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 100)
    @Column(nullable = false)
    private String fullName;

    @NotBlank(message = "National ID is required")
    @Column(unique = true, nullable = false)
    private String nationalIdNumber;

    @NotNull(message = "Date of birth is required")
    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @NotBlank(message = "District is required")
    private String district;

    @NotBlank(message = "Email is required")
    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    @Column(nullable = false)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    private LocalDate registrationDate;

    @OneToOne(mappedBy = "citizen", cascade = CascadeType.ALL)
    private UserAccount userAccount;

    @OneToMany(mappedBy = "citizen", cascade = CascadeType.ALL)
    private List<ServiceRequest> serviceRequests;

    @OneToMany(mappedBy = "citizen", cascade = CascadeType.ALL)
    private List<Grievance> grievances;

    @PrePersist
    protected void onCreate() {
        this.registrationDate = LocalDate.now();
    }

    public enum VerificationStatus {
        PENDING, VERIFIED, REJECTED
    }

    // Getters and Setters
    public Long getCitizenId() { return citizenId; }
    public void setCitizenId(Long citizenId) { this.citizenId = citizenId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getNationalIdNumber() { return nationalIdNumber; }
    public void setNationalIdNumber(String nationalIdNumber) { this.nationalIdNumber = nationalIdNumber; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public UserAccount getUserAccount() { return userAccount; }
    public void setUserAccount(UserAccount userAccount) { this.userAccount = userAccount; }
    public List<ServiceRequest> getServiceRequests() { return serviceRequests; }
    public void setServiceRequests(List<ServiceRequest> serviceRequests) { this.serviceRequests = serviceRequests; }
    public List<Grievance> getGrievances() { return grievances; }
    public void setGrievances(List<Grievance> grievances) { this.grievances = grievances; }
}
