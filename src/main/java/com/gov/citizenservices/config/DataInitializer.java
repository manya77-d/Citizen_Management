package com.gov.citizenservices.config;

import com.gov.citizenservices.model.*;
import com.gov.citizenservices.repository.*;
import com.gov.citizenservices.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserAccountRepository userRepo;
    @Autowired
    private CitizenRepository citizenRepo;
    @Autowired
    private ServiceRequestRepository serviceRequestRepo;
    @Autowired
    private GrievanceRepository grievanceRepo;
    @Autowired
    private ApprovalStageRepository approvalRepo;
    @Autowired
    private SlaMetricRepository slaRepo;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private AnalyticsService analyticsService;

    @Override
    public void run(String... args) {

        // Admin account
        if (!userRepo.existsByUsername("admin@gov.in")) {
            UserAccount admin = new UserAccount();
            admin.setUsername("admin@gov.in");
            admin.setPassword(encoder.encode("admin123"));
            admin.setRole(UserAccount.Role.ADMIN);
            userRepo.save(admin);
        }

        // Officer accounts
        String[][] officers = {
            {"officer@gov.in", "officer123", "SERVICE_OFFICER"},
            {"verifier@gov.in", "verifier123", "VERIFICATION_OFFICER"},
            {"head@gov.in", "head123", "DEPARTMENT_HEAD"},
            {"grievance@gov.in", "grievance123", "GRIEVANCE_OFFICER"}
        };
        for (String[] o : officers) {
            if (!userRepo.existsByUsername(o[0])) {
                UserAccount ua = new UserAccount();
                ua.setUsername(o[0]);
                ua.setPassword(encoder.encode(o[1]));
                ua.setRole(UserAccount.Role.valueOf(o[2]));
                userRepo.save(ua);
            }
        }

        // Sample citizens
        if (citizenRepo.count() == 0) {
            String[][] citizens = {
                {"Ramesh Kumar", "AADHAAR001", "ramesh@example.com", "9876543210", "Chennai"},
                {"Priya Sharma", "AADHAAR002", "priya@example.com", "9123456780", "Coimbatore"},
                {"Suresh Babu", "AADHAAR003", "suresh@example.com", "9988776655", "Madurai"},
                {"Lakshmi Devi", "AADHAAR004", "lakshmi@example.com", "9765432109", "Salem"},
                {"Arjun Nair", "AADHAAR005", "arjun@example.com", "9654321098", "Trichy"}
            };

            Citizen.VerificationStatus[] statuses = {
                Citizen.VerificationStatus.VERIFIED,
                Citizen.VerificationStatus.VERIFIED,
                Citizen.VerificationStatus.PENDING,
                Citizen.VerificationStatus.VERIFIED,
                Citizen.VerificationStatus.REJECTED
            };

            for (int i = 0; i < citizens.length; i++) {
                Citizen c = new Citizen();
                c.setFullName(citizens[i][0]);
                c.setNationalIdNumber(citizens[i][1]);
                c.setEmail(citizens[i][2]);
                c.setPhone(citizens[i][3]);
                c.setDistrict(citizens[i][4]);
                c.setDateOfBirth(LocalDate.of(1985 + i, 3 + i, 10 + i));
                c.setAddress("123, Main Street, " + citizens[i][4]);
                c.setVerificationStatus(statuses[i]);
                Citizen saved = citizenRepo.save(c);

                // Citizen user account
                if (!userRepo.existsByUsername(citizens[i][2])) {
                    UserAccount ua = new UserAccount();
                    ua.setUsername(citizens[i][2]);
                    ua.setPassword(encoder.encode("citizen123"));
                    ua.setRole(UserAccount.Role.CITIZEN);
                    ua.setCitizen(saved);
                    userRepo.save(ua);
                }
            }

            // Sample service requests
            Citizen c1 = citizenRepo.findByEmail("ramesh@example.com").orElse(null);
            Citizen c2 = citizenRepo.findByEmail("priya@example.com").orElse(null);
            Citizen c3 = citizenRepo.findByEmail("lakshmi@example.com").orElse(null);

            if (c1 != null) {
                ServiceRequest sr1 = new ServiceRequest();
                sr1.setCitizen(c1);
                sr1.setServiceType("Birth Certificate");
                sr1.setRequestStatus(ServiceRequest.RequestStatus.APPROVED);
                sr1.setSupportingDocuments("hospital_cert.pdf,id_proof.pdf");
                sr1.setAssignedOfficer("Officer Rajan");
                sr1.setCompletionDate(LocalDate.now().minusDays(5));
                ServiceRequest saved1 = serviceRequestRepo.save(sr1);

                ApprovalStage stage1 = new ApprovalStage();
                stage1.setServiceRequest(saved1);
                stage1.setDepartment("Civil Registration");
                stage1.setApproverName("Dept Head Kumar");
                stage1.setStageStatus(ApprovalStage.StageStatus.APPROVED);
                stage1.setActionDate(LocalDate.now().minusDays(5));
                stage1.setStageOrder(1);
                approvalRepo.save(stage1);

                ServiceRequest sr2 = new ServiceRequest();
                sr2.setCitizen(c1);
                sr2.setServiceType("Income Certificate");
                sr2.setRequestStatus(ServiceRequest.RequestStatus.UNDER_REVIEW);
                sr2.setSupportingDocuments("salary_slip.pdf");
                serviceRequestRepo.save(sr2);
            }

            if (c2 != null) {
                ServiceRequest sr3 = new ServiceRequest();
                sr3.setCitizen(c2);
                sr3.setServiceType("Caste Certificate");
                sr3.setRequestStatus(ServiceRequest.RequestStatus.SUBMITTED);
                sr3.setSupportingDocuments("ration_card.pdf");
                ServiceRequest saved3 = serviceRequestRepo.save(sr3);

                ApprovalStage pending = new ApprovalStage();
                pending.setServiceRequest(saved3);
                pending.setDepartment("Social Welfare");
                pending.setStageStatus(ApprovalStage.StageStatus.PENDING);
                pending.setStageOrder(1);
                approvalRepo.save(pending);
            }

            if (c3 != null) {
                ServiceRequest sr4 = new ServiceRequest();
                sr4.setCitizen(c3);
                sr4.setServiceType("Building Permission");
                sr4.setRequestStatus(ServiceRequest.RequestStatus.REJECTED);
                sr4.setSupportingDocuments("site_plan.pdf");
                sr4.setRemarks("Incomplete documents. Please resubmit with NOC.");
                sr4.setCompletionDate(LocalDate.now().minusDays(10));
                serviceRequestRepo.save(sr4);
            }

            // Sample grievances
            if (c1 != null) {
                Grievance g1 = new Grievance();
                g1.setCitizen(c1);
                g1.setDepartment("Civil Registration");
                g1.setSubject("Delay in certificate issuance");
                g1.setDescription("My birth certificate application has been pending for over 45 days. Urgent action required.");
                g1.setGrievanceStatus(Grievance.GrievanceStatus.IN_PROGRESS);
                g1.setAssignedOfficer("Grievance Officer Meena");
                grievanceRepo.save(g1);
            }

            if (c2 != null) {
                Grievance g2 = new Grievance();
                g2.setCitizen(c2);
                g2.setDepartment("Revenue Department");
                g2.setSubject("Incorrect information on income certificate");
                g2.setDescription("The issued income certificate shows incorrect income amount. Please correct and reissue.");
                g2.setGrievanceStatus(Grievance.GrievanceStatus.OPEN);
                grievanceRepo.save(g2);
            }

            if (c3 != null) {
                Grievance g3 = new Grievance();
                g3.setCitizen(c3);
                g3.setDepartment("Urban Development");
                g3.setSubject("Unfair rejection of building permit");
                g3.setDescription("My building permit was rejected without proper review. All documents were complete.");
                g3.setGrievanceStatus(Grievance.GrievanceStatus.RESOLVED);
                g3.setResolutionRemarks("Reviewed and found valid reason for rejection. Reapplication allowed.");
                g3.setResolvedDate(LocalDate.now().minusDays(3));
                grievanceRepo.save(g3);
            }

            // SLA Metrics
            analyticsService.computeAndStoreSlaMetrics();
        }
    }
}
