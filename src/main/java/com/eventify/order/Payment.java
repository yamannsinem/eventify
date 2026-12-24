package com.eventify.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private TicketOrder ticketOrder;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(nullable = false)
    private int amount;

    @Column(name = "refunded_amount", nullable = false)
    private int refundedAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    protected Payment() {
    }

    public Payment(TicketOrder ticketOrder, String reference, LocalDateTime createdAt) {
        this.ticketOrder = ticketOrder;
        this.reference = reference;
        this.amount = ticketOrder.getTotal();
        this.method = amount == 0 ? PaymentMethod.FREE : PaymentMethod.CARD;
        this.status = PaymentStatus.COMPLETED;
        this.createdAt = createdAt;
        ticketOrder.setPayment(this);
    }

    public void refund(int value, boolean fully, LocalDateTime now) {
        this.refundedAmount += value;
        this.status = fully ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;
        this.refundedAt = now;
    }

    public Long getId() {
        return id;
    }

    public TicketOrder getTicketOrder() {
        return ticketOrder;
    }

    public String getReference() {
        return reference;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public int getAmount() {
        return amount;
    }

    public int getRefundedAmount() {
        return refundedAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRefundedAt() {
        return refundedAt;
    }
}
