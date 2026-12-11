
package com.ramadanlink.ramadanlink.application;

import com.ramadanlink.ramadanlink.opportunity.Opportunity;
import com.ramadanlink.ramadanlink.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "volunteer_applications",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_volunteer_opportunity_application",
            columnNames = {"opportunity_id", "volunteer_id"}
        )
    }
)
public class VolunteerApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private Opportunity opportunity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private User volunteer;

    @Column(length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected VolunteerApplication() {
    }

    public VolunteerApplication(
            Opportunity opportunity,
            User volunteer,
            String message
    ) {
        this.opportunity = opportunity;
        this.volunteer = volunteer;
        this.message = message;
        this.status = ApplicationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = ApplicationStatus.PENDING;
        }
    }

    public Long getId() {
        return id;
    }

    public Opportunity getOpportunity() {
        return opportunity;
    }

    public User getVolunteer() {
        return volunteer;
    }

    public String getMessage() {
        return message;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}
