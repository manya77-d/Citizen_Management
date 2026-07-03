package com.gov.citizenservices.controller;

import com.gov.citizenservices.model.Citizen;
import com.gov.citizenservices.service.CitizenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
public class CitizenController {

    @Autowired
    private CitizenService citizenService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("citizen", new Citizen());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerCitizen(@Valid @ModelAttribute("citizen") Citizen citizen,
                                   BindingResult result,
                                   @RequestParam("password") String password,
                                   @RequestParam(value="confirmPassword", required=false) String confirmPassword,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        if (password == null || password.length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters.");
            return "auth/register";
        }
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "auth/register";
        }
        try {
            citizenService.registerCitizen(citizen, password);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/profile")
    public String viewProfile(Authentication auth, Model model) {
        citizenService.getCitizenByEmail(auth.getName()).ifPresent(c -> model.addAttribute("citizen", c));
        return "citizen/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute Citizen citizen,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            citizenService.updateProfile(citizen);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    // Officer: List all citizens
    @GetMapping("/officer/citizens")
    public String listCitizens(Model model) {
        model.addAttribute("citizens", citizenService.getAllCitizens());
        return "citizen/list";
    }

    // Officer: View citizen details
    @GetMapping("/officer/citizens/{id}")
    public String viewCitizen(@PathVariable Long id, Model model) {
        citizenService.getCitizenById(id).ifPresent(c -> model.addAttribute("citizen", c));
        return "citizen/detail";
    }

    // Officer: Verify/Reject citizen
    @PostMapping("/officer/citizens/{id}/verify")
    public String verifyCitizen(@PathVariable Long id,
                                 @RequestParam Citizen.VerificationStatus status,
                                 RedirectAttributes redirectAttributes) {
        citizenService.verifyIdentity(id, status);
        redirectAttributes.addFlashAttribute("success", "Citizen verification updated to: " + status);
        return "redirect:/officer/citizens/" + id;
    }
}
