package com.eventify.ticket;

import com.eventify.event.Event;
import com.eventify.order.TicketOrder;
import com.eventify.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Column(name = "seat_label", nullable = false, length = 5)
    private String seatLabel;

    @Column(name = "seat_lock", unique = true, length = 40)
    private String seatLock;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(nullable = false)
    private int price;

    @Column(unique = true, length = 20)
    private String code;

    @Column(name = "held_until")
    private LocalDateTime heldUntil;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private TicketOrder ticketOrder;

    protected Ticket() {
    }

    public Ticket(Event event, User owner, String seatLabel, LocalDateTime now, LocalDateTime heldUntil) {
        this.event = event;
        this.owner = owner;
        this.seatLabel = seatLabel;
        this.seatLock = event.getId() + "-" + seatLabel;
        this.status = TicketStatus.HELD;
        this.price = event.getPrice();
        this.createdAt = now;
        this.heldUntil = heldUntil;
    }

    public void markPaid(String code, LocalDateTime now) {
        this.status = TicketStatus.PAID;
        this.code = code;
        this.paidAt = now;
    }

    public void markPaid(String code, TicketOrder order, LocalDateTime now) {
        markPaid(code, now);
        this.ticketOrder = order;
    }

    public void cancel(LocalDateTime now) {
        this.status = TicketStatus.CANCELLED;
        this.cancelledAt = now;
        this.seatLock = null;
    }

    public boolean canBeCancelledAt(LocalDateTime now) {
        return status == TicketStatus.PAID && event.getStartsAt().minusHours(24).isAfter(now);
    }

    public Long getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public User getOwner() {
        return owner;
    }

    public String getSeatLabel() {
        return seatLabel;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public int getPrice() {
        return price;
    }

    public String getCode() {
        return code;
    }

    public LocalDateTime getHeldUntil() {
        return heldUntil;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public TicketOrder getTicketOrder() {
        return ticketOrder;
    }

    public int getPaidPrice() {
        return ticketOrder == null ? price : ticketOrder.priceAfterDiscount(price);
    }
}
