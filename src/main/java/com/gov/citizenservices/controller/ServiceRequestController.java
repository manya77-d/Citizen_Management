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
public class ServiceRequestController {

    @Autowired
    private ServiceRequestService serviceRequestService;
    @Autowired
    private CitizenService citizenService;

    @GetMapping("/services")
    public String listServices(Authentication auth, Model model) {
        boolean isOfficer = auth.getAuthorities().stream()
            .anyMatch(a -> !a.getAuthority().equals("ROLE_CITIZEN"));

        if (isOfficer) {
            model.addAttribute("requests", serviceRequestService.getAllRequests());
            model.addAttribute("isOfficer", true);
        } else {
            citizenService.getCitizenByEmail(auth.getName()).ifPresent(c -> {
                model.addAttribute("requests", serviceRequestService.getRequestsByCitizen(c.getCitizenId()));
                model.addAttribute("citizen", c);
            });
        }
        return "service/list";
    }

    @GetMapping("/services/new")
    public String newServiceForm(Model model) {
        model.addAttribute("serviceRequest", new ServiceRequest());
        model.addAttribute("serviceTypes", new String[]{
            "Birth Certificate", "Death Certificate", "Income Certificate",
            "Caste Certificate", "Domicile Certificate", "Building Permission",
            "Trade License", "Marriage Certificate", "Residence Certificate"
        });
        return "service/form";
    }

    @PostMapping("/services/submit")
    public String submitApplication(@Valid @ModelAttribute("serviceRequest") ServiceRequest request,
                                     BindingResult result,
                                     Authentication auth,
                                     RedirectAttributes redirectAttributes,
                                     Model model) {
        if (result.hasErrors()) {
            model.addAttribute("serviceTypes", new String[]{
                "Birth Certificate", "Death Certificate", "Income Certificate",
                "Caste Certificate", "Domicile Certificate", "Building Permission",
                "Trade License", "Marriage Certificate", "Residence Certificate"
            });
            return "service/form";
        }
        try {
            Citizen citizen = citizenService.getCitizenByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Citizen not found"));
            ServiceRequest saved = serviceRequestService.submitApplication(request, citizen.getCitizenId());
            redirectAttributes.addFlashAttribute("success", "Application submitted! Request ID: " + saved.getRequestId());
            return "redirect:/services";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/services/new";
        }
    }

    @GetMapping("/services/{id}")
    public String viewRequest(@PathVariable Long id, Model model) {
        serviceRequestService.getRequestById(id).ifPresent(r -> model.addAttribute("request", r));
        return "service/detail";
    }

    @PostMapping("/officer/services/{id}/update")
    public String updateStatus(@PathVariable Long id,
                                @RequestParam ServiceRequest.RequestStatus status,
                                @RequestParam(required = false) String remarks,
                                RedirectAttributes redirectAttributes) {
        serviceRequestService.updateStatus(id, status, remarks);
        redirectAttributes.addFlashAttribute("success", "Request status updated to: " + status);
        return "redirect:/services/" + id;
    }
}
