package com.eventify.ticket;

import com.eventify.event.Event;
import com.eventify.order.CouponException;
import com.eventify.order.OrderService;
import com.eventify.order.TicketOrder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.util.List;

@Controller
public class TicketController {

    private final TicketService ticketService;
    private final OrderService orderService;

    public TicketController(TicketService ticketService, OrderService orderService) {
        this.ticketService = ticketService;
        this.orderService = orderService;
    }

    @GetMapping("/events/{id}/buy")
    public String buy(@PathVariable Long id) {
        return "redirect:/events/" + id + "#koltuklar";
    }

    @PostMapping("/events/{id}/hold")
    public String hold(@PathVariable Long id,
                       @RequestParam(name = "seats", required = false) List<String> seats,
                       Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        try {
            ticketService.holdSeats(id, seats, authentication.getName());
        } catch (TicketException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/events/" + id + "#koltuklar";
        }
        return "redirect:/checkout/" + id;
    }

    @GetMapping("/checkout/{eventId}")
    public String checkout(@PathVariable Long eventId,
                           Authentication authentication,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        List<Ticket> held = ticketService.heldTickets(eventId, authentication.getName());
        if (held.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Koltuk ayırma süren doldu, koltukları yeniden seçmelisin.");
            return "redirect:/events/" + eventId;
        }
        Event event = held.get(0).getEvent();
        long secondsLeft = Duration.between(ticketService.now(), held.get(0).getHeldUntil()).getSeconds();
        model.addAttribute("event", event);
        model.addAttribute("tickets", held);
        model.addAttribute("total", held.stream().mapToInt(Ticket::getPrice).sum());
        model.addAttribute("secondsLeft", Math.max(secondsLeft, 0));
        return "tickets/checkout";
    }

    @PostMapping("/checkout/{eventId}/pay")
    public String pay(@PathVariable Long eventId,
                      @RequestParam(name = "couponCode", required = false) String couponCode,
                      Authentication authentication,
                      RedirectAttributes redirectAttributes) {
        try {
            TicketOrder order = orderService.checkout(eventId, authentication.getName(), couponCode);
            String discount = order.getDiscount() > 0 ? " Kupon ile ₺" + order.getDiscount() + " indirim uygulandı." : "";
            redirectAttributes.addFlashAttribute("success",
                    "Ödeme tamamlandı, " + order.getTicketCount() + " biletin hazır." + discount);
        } catch (CouponException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout/" + eventId;
        } catch (TicketException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/events/" + eventId;
        }
        return "redirect:/tickets";
    }

    @PostMapping("/checkout/{eventId}/release")
    public String release(@PathVariable Long eventId, Authentication authentication, RedirectAttributes redirectAttributes) {
        ticketService.releaseHolds(eventId, authentication.getName());
        redirectAttributes.addFlashAttribute("info", "Koltuk seçimin iptal edildi.");
        return "redirect:/events/" + eventId;
    }

    @GetMapping("/tickets")
    public String myTickets(Authentication authentication, Model model) {
        model.addAttribute("tickets", ticketService.myTickets(authentication.getName()));
        model.addAttribute("now", ticketService.now());
        return "tickets/list";
    }

    @PostMapping("/tickets/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            Ticket ticket = orderService.cancelTicket(id, authentication.getName());
            redirectAttributes.addFlashAttribute("success",
                    ticket.getCode() + " numaralı bilet iptal edildi, ₺" + ticket.getPaidPrice() + " iade edilecek.");
        } catch (TicketException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tickets";
    }
}
