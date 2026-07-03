package com.gov.citizenservices.repository;

import com.gov.citizenservices.model.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    List<ServiceRequest> findByCitizenCitizenId(Long citizenId);
    List<ServiceRequest> findByRequestStatus(ServiceRequest.RequestStatus status);
    List<ServiceRequest> findByServiceType(String serviceType);
    long countByRequestStatus(ServiceRequest.RequestStatus status);

    @Query("SELECT s FROM ServiceRequest s WHERE s.citizen.citizenId = :citizenId ORDER BY s.submissionDate DESC")
    List<ServiceRequest> findByCitizenIdOrderByDate(Long citizenId);
}
