package com.eventify.user;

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
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "organizer_applications")
public class OrganizerApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "organization_name", nullable = false, length = 100)
    private String organizationName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false, length = 50)
    private String city;

    @Column(length = 200)
    private String website;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "admin_note", length = 500)
    private String adminNote;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;

    protected OrganizerApplication() {
    }

    public OrganizerApplication(User user, String organizationName, String phone, String city, String website,
                                String description, LocalDateTime now) {
        this.user = user;
        this.organizationName = organizationName;
        this.phone = phone;
        this.city = city;
        this.website = website;
        this.description = description;
        this.status = ApplicationStatus.PENDING;
        this.createdAt = now;
    }

    public void approve(LocalDateTime now) {
        this.status = ApplicationStatus.APPROVED;
        this.decidedAt = now;
    }

    public void reject(String note, LocalDateTime now) {
        this.status = ApplicationStatus.REJECTED;
        this.adminNote = note;
        this.decidedAt = now;
    }

    public boolean isPending() {
        return status == ApplicationStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getPhone() {
        return phone;
    }

    public String getCity() {
        return city;
    }

    public String getWebsite() {
        return website;
    }

    public String getDescription() {
        return description;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }
}
