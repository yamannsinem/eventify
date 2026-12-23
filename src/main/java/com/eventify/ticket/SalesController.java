package com.eventify.ticket;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class SalesController {

    private final TicketService ticketService;

    public SalesController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/organizer/sales")
    public String organizerSales(Authentication authentication, Model model) {
        return showReport(ticketService.salesReport(authentication.getName(), false), model);
    }

    @GetMapping("/admin/sales")
    public String adminSales(Authentication authentication, Model model) {
        return showReport(ticketService.salesReport(authentication.getName(), true), model);
    }

    private String showReport(List<SalesRow> rows, Model model) {
        model.addAttribute("rows", rows);
        model.addAttribute("totalSold", rows.stream().mapToInt(SalesRow::sold).sum());
        model.addAttribute("totalRevenue", rows.stream().mapToInt(SalesRow::revenue).sum());
        return "organizer/sales";
    }
}
