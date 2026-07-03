package com.gov.citizenservices.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sla_metric")
public class SlaMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long metricId;

    private String department;

    private String serviceType;

    private String reportingMonth;

    @Column(precision = 6, scale = 2)
    private BigDecimal averageTurnaroundDays;

    @Column(precision = 5, scale = 2)
    private BigDecimal slaComplianceRate;

    private Integer totalRequests;
    private Integer completedOnTime;
    private Integer slaBreaches;

    // Getters and Setters
    public Long getMetricId() { return metricId; }
    public void setMetricId(Long metricId) { this.metricId = metricId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public String getReportingMonth() { return reportingMonth; }
    public void setReportingMonth(String reportingMonth) { this.reportingMonth = reportingMonth; }
    public BigDecimal getAverageTurnaroundDays() { return averageTurnaroundDays; }
    public void setAverageTurnaroundDays(BigDecimal averageTurnaroundDays) { this.averageTurnaroundDays = averageTurnaroundDays; }
    public BigDecimal getSlaComplianceRate() { return slaComplianceRate; }
    public void setSlaComplianceRate(BigDecimal slaComplianceRate) { this.slaComplianceRate = slaComplianceRate; }
    public Integer getTotalRequests() { return totalRequests; }
    public void setTotalRequests(Integer totalRequests) { this.totalRequests = totalRequests; }
    public Integer getCompletedOnTime() { return completedOnTime; }
    public void setCompletedOnTime(Integer completedOnTime) { this.completedOnTime = completedOnTime; }
    public Integer getSlaBreaches() { return slaBreaches; }
    public void setSlaBreaches(Integer slaBreaches) { this.slaBreaches = slaBreaches; }
}
