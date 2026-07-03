package com.gov.citizenservices.controller;

import com.gov.citizenservices.model.*;
import com.gov.citizenservices.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GrievanceController {

    @Autowired
    private GrievanceService grievanceService;
    @Autowired
    private CitizenService citizenService;

    @GetMapping("/grievances")
    public String listGrievances(Authentication auth, Model model) {
        boolean isOfficer = auth.getAuthorities().stream()
            .anyMatch(a -> !a.getAuthority().equals("ROLE_CITIZEN"));

        if (isOfficer) {
            model.addAttribute("grievances", grievanceService.getAllGrievances());
            model.addAttribute("isOfficer", true);
        } else {
            citizenService.getCitizenByEmail(auth.getName()).ifPresent(c -> {
                model.addAttribute("grievances", grievanceService.getGrievancesByCitizen(c.getCitizenId()));
                model.addAttribute("citizen", c);
            });
        }
        return "grievance/list";
    }

    @GetMapping("/grievances/new")
    public String newGrievanceForm(Model model) {
        model.addAttribute("grievance", new Grievance());
        model.addAttribute("departments", new String[]{
            "Civil Registration", "Revenue Department", "Social Welfare",
            "Urban Development", "Commerce Department", "General Administration",
            "Health Department", "Education Department", "Transport Department"
        });
        return "grievance/form";
    }

    @PostMapping("/grievances/submit")
    public String submitGrievance(@Valid @ModelAttribute("grievance") Grievance grievance,
                                   BindingResult result,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("departments", new String[]{
                "Civil Registration", "Revenue Department", "Social Welfare",
                "Urban Development", "Commerce Department", "General Administration",
                "Health Department", "Education Department", "Transport Department"
            });
            return "grievance/form";
        }
        try {
            Citizen citizen = citizenService.getCitizenByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Citizen not found"));
            Grievance saved = grievanceService.logGrievance(grievance, citizen.getCitizenId());
            redirectAttributes.addFlashAttribute("success", "Grievance filed! ID: " + saved.getGrievanceId());
            return "redirect:/grievances";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/grievances/new";
        }
    }

    @GetMapping("/grievances/{id}")
    public String viewGrievance(@PathVariable Long id, Model model) {
        grievanceService.getById(id).ifPresent(g -> model.addAttribute("grievance", g));
        return "grievance/detail";
    }

    @PostMapping("/officer/grievances/{id}/assign")
    public String assignGrievance(@PathVariable Long id,
                                   @RequestParam String officerName,
                                   RedirectAttributes redirectAttributes) {
        grievanceService.assignGrievance(id, officerName);
        redirectAttributes.addFlashAttribute("success", "Grievance assigned to: " + officerName);
        return "redirect:/grievances/" + id;
    }

    @PostMapping("/officer/grievances/{id}/update")
    public String updateStatus(@PathVariable Long id,
                                @RequestParam Grievance.GrievanceStatus status,
                                @RequestParam(required = false) String remarks,
                                RedirectAttributes redirectAttributes) {
        grievanceService.updateStatus(id, status, remarks);
        redirectAttributes.addFlashAttribute("success", "Grievance status updated to: " + status);
        return "redirect:/grievances/" + id;
    }

    @PostMapping("/grievances/{id}/close")
    public String closeGrievance(@PathVariable Long id,
                                  @RequestParam(required = false) String remarks,
                                  @RequestParam(defaultValue = "3") int rating,
                                  @RequestParam(required = false) String feedback,
                                  RedirectAttributes redirectAttributes) {
        grievanceService.closeGrievance(id, remarks, rating, feedback);
        redirectAttributes.addFlashAttribute("success", "Grievance closed. Thank you for your feedback!");
        return "redirect:/grievances";
    }
}
