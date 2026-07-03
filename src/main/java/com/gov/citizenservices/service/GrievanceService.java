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
public class GrievanceService {

    @Autowired
    private GrievanceRepository grievanceRepository;

    @Autowired
    private CitizenRepository citizenRepository;

    public Grievance logGrievance(Grievance grievance, Long citizenId) {
        Citizen citizen = citizenRepository.findById(citizenId)
            .orElseThrow(() -> new RuntimeException("Citizen not found"));
        grievance.setCitizen(citizen);
        grievance.setGrievanceStatus(Grievance.GrievanceStatus.OPEN);
        return grievanceRepository.save(grievance);
    }

    public Grievance assignGrievance(Long grievanceId, String officerName) {
        Grievance grievance = grievanceRepository.findById(grievanceId)
            .orElseThrow(() -> new RuntimeException("Grievance not found"));
        grievance.setAssignedOfficer(officerName);
        grievance.setGrievanceStatus(Grievance.GrievanceStatus.ASSIGNED);
        return grievanceRepository.save(grievance);
    }

    public Grievance updateStatus(Long grievanceId, Grievance.GrievanceStatus status, String remarks) {
        Grievance grievance = grievanceRepository.findById(grievanceId)
            .orElseThrow(() -> new RuntimeException("Grievance not found"));
        grievance.setGrievanceStatus(status);
        if (remarks != null) grievance.setResolutionRemarks(remarks);
        if (status == Grievance.GrievanceStatus.RESOLVED || status == Grievance.GrievanceStatus.CLOSED) {
            grievance.setResolvedDate(LocalDate.now());
        }
        return grievanceRepository.save(grievance);
    }

    public Grievance closeGrievance(Long grievanceId, String remarks, int rating, String feedback) {
        Grievance grievance = grievanceRepository.findById(grievanceId)
            .orElseThrow(() -> new RuntimeException("Grievance not found"));
        grievance.setGrievanceStatus(Grievance.GrievanceStatus.CLOSED);
        grievance.setResolutionRemarks(remarks);
        grievance.setFeedbackRating(rating);
        grievance.setFeedbackComments(feedback);
        grievance.setResolvedDate(LocalDate.now());
        return grievanceRepository.save(grievance);
    }

    public List<Grievance> getGrievancesByCitizen(Long citizenId) {
        return grievanceRepository.findByCitizenCitizenId(citizenId);
    }

    public List<Grievance> getAllGrievances() {
        return grievanceRepository.findAll();
    }

    public Optional<Grievance> getById(Long id) {
        return grievanceRepository.findById(id);
    }

    public List<Grievance> getByStatus(Grievance.GrievanceStatus status) {
        return grievanceRepository.findByGrievanceStatus(status);
    }

    public long countByStatus(Grievance.GrievanceStatus status) {
        return grievanceRepository.countByGrievanceStatus(status);
    }
}
