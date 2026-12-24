package com.eventify.audit;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/logs")
public class AdminAuditController {

    private final AuditService auditService;

    public AdminAuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) AuditAction action, Model model) {
        model.addAttribute("logs", auditService.latest(action));
        model.addAttribute("actions", AuditAction.values());
        model.addAttribute("selectedAction", action);
        return "admin/logs";
    }
}
