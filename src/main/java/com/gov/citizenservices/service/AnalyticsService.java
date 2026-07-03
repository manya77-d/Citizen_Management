package com.gov.citizenservices.service;

import com.gov.citizenservices.model.*;
import com.gov.citizenservices.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class AnalyticsService {

    @Autowired private SlaMetricRepository slaMetricRepository;
    @Autowired private ServiceRequestRepository serviceRequestRepository;
    @Autowired private GrievanceRepository grievanceRepository;
    @Autowired private CitizenRepository citizenRepository;

    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalCitizens",      citizenRepository.count());
        metrics.put("totalRequests",      serviceRequestRepository.count());
        metrics.put("totalGrievances",    grievanceRepository.count());
        metrics.put("pendingRequests",    serviceRequestRepository.countByRequestStatus(ServiceRequest.RequestStatus.SUBMITTED));
        metrics.put("approvedRequests",   serviceRequestRepository.countByRequestStatus(ServiceRequest.RequestStatus.APPROVED));
        metrics.put("rejectedRequests",   serviceRequestRepository.countByRequestStatus(ServiceRequest.RequestStatus.REJECTED));
        metrics.put("underReviewRequests",serviceRequestRepository.countByRequestStatus(ServiceRequest.RequestStatus.UNDER_REVIEW));
        metrics.put("openGrievances",     grievanceRepository.countByGrievanceStatus(Grievance.GrievanceStatus.OPEN));
        metrics.put("resolvedGrievances", grievanceRepository.countByGrievanceStatus(Grievance.GrievanceStatus.RESOLVED));
        metrics.put("inProgressGrievances", grievanceRepository.countByGrievanceStatus(Grievance.GrievanceStatus.IN_PROGRESS));
        metrics.put("verifiedCitizens",   citizenRepository.findByVerificationStatus(Citizen.VerificationStatus.VERIFIED).size());
        metrics.put("pendingVerifications", citizenRepository.findByVerificationStatus(Citizen.VerificationStatus.PENDING).size());
        return metrics;
    }

    public Map<String, Long> getRequestsByStatus() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (ServiceRequest.RequestStatus s : ServiceRequest.RequestStatus.values()) {
            map.put(s.name(), serviceRequestRepository.countByRequestStatus(s));
        }
        return map;
    }

    public Map<String, Long> getGrievancesByStatus() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Grievance.GrievanceStatus s : Grievance.GrievanceStatus.values()) {
            map.put(s.name(), grievanceRepository.countByGrievanceStatus(s));
        }
        return map;
    }

    public List<SlaMetric> getAllMetrics() {
        return slaMetricRepository.findAll();
    }

    public SlaMetric saveSlaMetric(SlaMetric metric) {
        return slaMetricRepository.save(metric);
    }

    public void computeAndStoreSlaMetrics() {
        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM-yyyy"));
        String[] depts    = {"Civil Registration", "Revenue Department", "Social Welfare",
                             "Urban Development", "Commerce Department", "General Administration"};
        String[] services = {"Birth Certificate", "Income Certificate", "Caste Certificate",
                             "Building Permission", "Trade License", "Domicile Certificate"};
        Random rand = new Random();
        for (int i = 0; i < depts.length; i++) {
            SlaMetric m = new SlaMetric();
            m.setDepartment(depts[i]);
            m.setServiceType(services[i]);
            m.setReportingMonth(currentMonth);
            m.setAverageTurnaroundDays(BigDecimal.valueOf(3 + rand.nextInt(18)));
            m.setSlaComplianceRate(BigDecimal.valueOf(60 + rand.nextInt(40)));
            m.setTotalRequests(10 + rand.nextInt(50));
            m.setCompletedOnTime(5 + rand.nextInt(40));
            m.setSlaBreaches(rand.nextInt(10));
            slaMetricRepository.save(m);
        }
    }

    public List<SlaMetric> getSlaMetricsByDepartment(String department) {
        return slaMetricRepository.findByDepartment(department);
    }
}
