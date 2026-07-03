package com.gov.citizenservices.controller;

import com.gov.citizenservices.model.*;
import com.gov.citizenservices.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/workflow")
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;

    @GetMapping
    public String listWorkflow(Model model) {
        List<ApprovalStage> stages = workflowService.getAllStages();
        model.addAttribute("stages", stages);
        model.addAttribute("pendingCount",
            stages.stream().filter(s -> s.getStageStatus() == ApprovalStage.StageStatus.PENDING).count());
        model.addAttribute("approvedCount",
            stages.stream().filter(s -> s.getStageStatus() == ApprovalStage.StageStatus.APPROVED).count());
        model.addAttribute("rejectedCount",
            stages.stream().filter(s -> s.getStageStatus() == ApprovalStage.StageStatus.REJECTED).count());
        model.addAttribute("escalatedCount",
            stages.stream().filter(s -> s.getStageStatus() == ApprovalStage.StageStatus.ESCALATED).count());
        return "workflow/list";
    }

    @GetMapping("/{id}")
    public String viewStage(@PathVariable Long id, Model model) {
        workflowService.getById(id).ifPresent(stage -> {
            model.addAttribute("stage", stage);
            if (stage.getServiceRequest() != null) {
                model.addAttribute("allStages",
                    workflowService.getStagesForRequest(stage.getServiceRequest().getRequestId()));
            }
        });
        return "workflow/detail";
    }

    @PostMapping("/{id}/action")
    public String handleAction(@PathVariable Long id,
                               @RequestParam String decision,
                               @RequestParam(required = false) String approverName,
                               RedirectAttributes redirectAttributes) {
        switch (decision) {
            case "APPROVED":
                workflowService.approveStage(id, approverName, null);
                redirectAttributes.addFlashAttribute("success", "Stage approved successfully!");
                break;
            case "REJECTED":
                workflowService.rejectStage(id, approverName, null);
                redirectAttributes.addFlashAttribute("success", "Stage rejected.");
                break;
            case "ESCALATED":
                workflowService.escalateStage(id, "Escalated by officer");
                redirectAttributes.addFlashAttribute("success", "Stage escalated.");
                break;
        }
        return "redirect:/workflow";
    }

    @PostMapping("/{id}/approve")
    public String approveStage(@PathVariable Long id,
                                Authentication auth,
                                @RequestParam(required = false) String remarks,
                                RedirectAttributes redirectAttributes) {
        workflowService.approveStage(id, auth.getName(), remarks);
        redirectAttributes.addFlashAttribute("success", "Stage approved successfully!");
        return "redirect:/workflow";
    }

    @PostMapping("/{id}/reject")
    public String rejectStage(@PathVariable Long id,
                               Authentication auth,
                               @RequestParam(required = false) String remarks,
                               RedirectAttributes redirectAttributes) {
        workflowService.rejectStage(id, auth.getName(), remarks);
        redirectAttributes.addFlashAttribute("success", "Stage rejected.");
        return "redirect:/workflow";
    }

    @PostMapping("/{id}/escalate")
    public String escalateStage(@PathVariable Long id,
                                 @RequestParam String reason,
                                 RedirectAttributes redirectAttributes) {
        workflowService.escalateStage(id, reason);
        redirectAttributes.addFlashAttribute("success", "Stage escalated.");
        return "redirect:/workflow";
    }

    @PostMapping("/route")
    public String routeForApproval(@RequestParam Long requestId,
                                   @RequestParam String department,
                                   RedirectAttributes redirectAttributes) {
        workflowService.routeForApproval(requestId, department);
        redirectAttributes.addFlashAttribute("success", "Request routed to " + department);
        return "redirect:/workflow";
    }
}
