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
public class ServiceRequestService {

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Autowired
    private ApprovalStageRepository approvalStageRepository;

    @Autowired
    private CitizenRepository citizenRepository;

    public ServiceRequest submitApplication(ServiceRequest request, Long citizenId) {
        Citizen citizen = citizenRepository.findById(citizenId)
            .orElseThrow(() -> new RuntimeException("Citizen not found"));
        request.setCitizen(citizen);
        request.setRequestStatus(ServiceRequest.RequestStatus.SUBMITTED);
        ServiceRequest saved = serviceRequestRepository.save(request);

        // Create initial approval stage
        ApprovalStage stage = new ApprovalStage();
        stage.setServiceRequest(saved);
        stage.setDepartment(getDepartmentForService(request.getServiceType()));
        stage.setStageStatus(ApprovalStage.StageStatus.PENDING);
        stage.setStageOrder(1);
        approvalStageRepository.save(stage);

        return saved;
    }

    private String getDepartmentForService(String serviceType) {
        return switch (serviceType) {
            case "Birth Certificate" -> "Civil Registration";
            case "Death Certificate" -> "Civil Registration";
            case "Income Certificate" -> "Revenue Department";
            case "Caste Certificate" -> "Social Welfare";
            case "Domicile Certificate" -> "Revenue Department";
            case "Building Permission" -> "Urban Development";
            case "Trade License" -> "Commerce Department";
            default -> "General Administration";
        };
    }

    public ServiceRequest updateStatus(Long requestId, ServiceRequest.RequestStatus status, String remarks) {
        ServiceRequest request = serviceRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setRequestStatus(status);
        request.setRemarks(remarks);
        if (status == ServiceRequest.RequestStatus.APPROVED || status == ServiceRequest.RequestStatus.REJECTED) {
            request.setCompletionDate(LocalDate.now());
        }
        return serviceRequestRepository.save(request);
    }

    public ServiceRequest uploadDocument(Long requestId, String documentName) {
        ServiceRequest request = serviceRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Request not found"));
        String existing = request.getSupportingDocuments();
        request.setSupportingDocuments(existing == null ? documentName : existing + "," + documentName);
        return serviceRequestRepository.save(request);
    }

    public List<ServiceRequest> getRequestsByCitizen(Long citizenId) {
        return serviceRequestRepository.findByCitizenCitizenId(citizenId);
    }

    public List<ServiceRequest> getAllRequests() {
        return serviceRequestRepository.findAll();
    }

    public Optional<ServiceRequest> getRequestById(Long id) {
        return serviceRequestRepository.findById(id);
    }

    public List<ServiceRequest> getRequestsByStatus(ServiceRequest.RequestStatus status) {
        return serviceRequestRepository.findByRequestStatus(status);
    }

    public long countByStatus(ServiceRequest.RequestStatus status) {
        return serviceRequestRepository.countByRequestStatus(status);
    }
}
