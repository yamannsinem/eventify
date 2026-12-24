package com.eventify.order;

import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketException;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class OrderService {

    private final TicketService ticketService;
    private final TicketRepository ticketRepository;
    private final TicketOrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CouponService couponService;

    public OrderService(TicketService ticketService, TicketRepository ticketRepository,
                        TicketOrderRepository orderRepository, PaymentRepository paymentRepository,
                        CouponService couponService) {
        this.ticketService = ticketService;
        this.ticketRepository = ticketRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.couponService = couponService;
    }

    @Transactional
    public TicketOrder checkout(Long eventId, String email, String couponCode) {
        List<Ticket> held = ticketService.heldTickets(eventId, email);
        if (held.isEmpty()) {
            throw new TicketException("Koltuk ayırma süren doldu, koltukları yeniden seçmelisin.");
        }
        int subtotal = held.stream().mapToInt(Ticket::getPrice).sum();
        Coupon coupon = couponService.findUsable(couponCode, subtotal);
        LocalDateTime now = ticketService.now();

        TicketOrder order = orderRepository.save(
                new TicketOrder(held.get(0).getOwner(), held.get(0).getEvent(), held, coupon, now));
        held.forEach(ticket -> ticket.markPaid(newCode("EVT-"), order, now));
        ticketRepository.saveAll(held);
        paymentRepository.save(new Payment(order, newCode("PAY-"), now));
        if (coupon != null) {
            coupon.use();
        }
        return order;
    }

    @Transactional
    public Ticket cancelTicket(Long ticketId, String email) {
        Ticket ticket = ticketService.cancel(ticketId, email);
        TicketOrder order = ticket.getTicketOrder();
        if (order != null && order.getPayment() != null) {
            order.getPayment().refund(ticket.getPaidPrice(), order.allCancelled(), ticketService.now());
        }
        return ticket;
    }

    @Transactional(readOnly = true)
    public List<TicketOrder> myOrders(String email) {
        return orderRepository.findByOwnerEmailIgnoreCaseOrderByCreatedAtDescIdDesc(email);
    }

    private static String newCode(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
