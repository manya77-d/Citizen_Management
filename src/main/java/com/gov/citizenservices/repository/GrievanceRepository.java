package com.gov.citizenservices.repository;

import com.gov.citizenservices.model.Grievance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {
    List<Grievance> findByCitizenCitizenId(Long citizenId);
    List<Grievance> findByGrievanceStatus(Grievance.GrievanceStatus status);
    List<Grievance> findByDepartment(String department);
    long countByGrievanceStatus(Grievance.GrievanceStatus status);
    List<Grievance> findByAssignedOfficer(String officer);
}
