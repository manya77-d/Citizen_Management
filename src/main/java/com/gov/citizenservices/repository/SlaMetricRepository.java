package com.gov.citizenservices.repository;

import com.gov.citizenservices.model.SlaMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SlaMetricRepository extends JpaRepository<SlaMetric, Long> {
    List<SlaMetric> findByDepartment(String department);
    List<SlaMetric> findByReportingMonth(String reportingMonth);
    List<SlaMetric> findByServiceType(String serviceType);
}
