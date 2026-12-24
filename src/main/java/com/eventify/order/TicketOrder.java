package com.eventify.order;

import com.eventify.event.Event;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class TicketOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User owner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Event event;

    @ManyToOne
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @Column(name = "ticket_count", nullable = false)
    private int ticketCount;

    @Column(nullable = false)
    private int subtotal;

    @Column(name = "discount_percent", nullable = false)
    private int discountPercent;

    @Column(nullable = false)
    private int discount;

    @Column(nullable = false)
    private int total;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "ticketOrder")
    @OrderBy("seatLabel")
    private List<Ticket> tickets = new ArrayList<>();

    @OneToOne(mappedBy = "ticketOrder")
    private Payment payment;

    protected TicketOrder() {
    }

    public TicketOrder(User owner, Event event, List<Ticket> tickets, Coupon coupon, LocalDateTime createdAt) {
        this.owner = owner;
        this.event = event;
        this.coupon = coupon;
        this.discountPercent = coupon == null ? 0 : coupon.getDiscountPercent();
        this.ticketCount = tickets.size();
        this.subtotal = tickets.stream().mapToInt(Ticket::getPrice).sum();
        this.total = tickets.stream().mapToInt(ticket -> priceAfterDiscount(ticket.getPrice())).sum();
        this.discount = subtotal - total;
        this.createdAt = createdAt;
        this.tickets.addAll(tickets);
    }

    public int priceAfterDiscount(int price) {
        return price - price * discountPercent / 100;
    }

    public boolean allCancelled() {
        return tickets.stream().allMatch(ticket -> ticket.getStatus() == TicketStatus.CANCELLED);
    }

    void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public Event getEvent() {
        return event;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public int getTicketCount() {
        return ticketCount;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public int getDiscount() {
        return discount;
    }

    public int getTotal() {
        return total;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public Payment getPayment() {
        return payment;
    }
}
