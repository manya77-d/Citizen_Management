package com.gov.citizenservices.controller;

import com.gov.citizenservices.model.*;
import com.gov.citizenservices.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
public class HomeController {

    @Autowired
    private CitizenService citizenService;
    @Autowired
    private AnalyticsService analyticsService;
    @Autowired
    private ServiceRequestService serviceRequestService;
    @Autowired
    private GrievanceService grievanceService;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Map<String, Object> metrics = analyticsService.getDashboardMetrics();
        model.addAllAttributes(metrics);

        boolean isOfficer = auth.getAuthorities().stream()
            .anyMatch(a -> !a.getAuthority().equals("ROLE_CITIZEN"));

        if (isOfficer) {
            model.addAttribute("recentRequests", serviceRequestService.getAllRequests()
                .stream().limit(5).toList());
            model.addAttribute("recentGrievances", grievanceService.getAllGrievances()
                .stream().limit(5).toList());
        } else {
            // Get citizen from username
            citizenService.getCitizenByEmail(auth.getName()).ifPresent(citizen -> {
                model.addAttribute("citizen", citizen);
                model.addAttribute("myRequests", serviceRequestService.getRequestsByCitizen(citizen.getCitizenId())
                    .stream().limit(3).toList());
                model.addAttribute("myGrievances", grievanceService.getGrievancesByCitizen(citizen.getCitizenId())
                    .stream().limit(3).toList());
            });
        }

        model.addAttribute("isOfficer", isOfficer);
        return "dashboard";
    }
}
