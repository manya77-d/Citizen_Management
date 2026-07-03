package com.gov.citizenservices.controller;

import com.gov.citizenservices.model.SlaMetric;
import com.gov.citizenservices.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping
    public String dashboard(Model model) {
        Map<String, Object> metrics = analyticsService.getDashboardMetrics();
        // Flatten map into model
        metrics.forEach(model::addAttribute);
        model.addAttribute("slaMetrics", analyticsService.getAllMetrics());

        // Status breakdown maps for charts
        model.addAttribute("requestsByStatus", analyticsService.getRequestsByStatus());
        model.addAttribute("grievancesByStatus", analyticsService.getGrievancesByStatus());
        return "analytics/dashboard";
    }

    @GetMapping("/sla")
    public String slaReport(Model model) {
        List<SlaMetric> metrics = analyticsService.getAllMetrics();
        model.addAttribute("slaMetrics", metrics);

        long compliant  = metrics.stream().filter(m -> m.getSlaComplianceRate() != null && m.getSlaComplianceRate().doubleValue() >= 90).count();
        long atRisk     = metrics.stream().filter(m -> m.getSlaComplianceRate() != null && m.getSlaComplianceRate().doubleValue() >= 70 && m.getSlaComplianceRate().doubleValue() < 90).count();
        long breached   = metrics.stream().filter(m -> m.getSlaComplianceRate() != null && m.getSlaComplianceRate().doubleValue() < 70).count();
        model.addAttribute("compliantCount", compliant);
        model.addAttribute("atRiskCount", atRisk);
        model.addAttribute("breachedCount", breached);
        return "analytics/sla";
    }

    @PostMapping("/sla/add")
    public String addSlaMetric(@RequestParam String department,
                               @RequestParam String serviceType,
                               @RequestParam String reportingMonth,
                               @RequestParam BigDecimal averageTurnaroundDays,
                               @RequestParam BigDecimal slaComplianceRate,
                               RedirectAttributes redirectAttributes) {
        SlaMetric m = new SlaMetric();
        m.setDepartment(department);
        m.setServiceType(serviceType);
        m.setReportingMonth(reportingMonth);
        m.setAverageTurnaroundDays(averageTurnaroundDays);
        m.setSlaComplianceRate(slaComplianceRate);
        analyticsService.saveSlaMetric(m);
        redirectAttributes.addFlashAttribute("success", "SLA metric saved successfully!");
        return "redirect:/analytics/sla";
    }

    @PostMapping("/refresh")
    public String refreshMetrics(RedirectAttributes redirectAttributes) {
        analyticsService.computeAndStoreSlaMetrics();
        redirectAttributes.addFlashAttribute("success", "SLA metrics refreshed successfully!");
        return "redirect:/analytics";
    }
}
