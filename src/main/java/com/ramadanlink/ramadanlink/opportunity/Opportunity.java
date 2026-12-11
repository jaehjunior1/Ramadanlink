
package com.ramadanlink.ramadanlink.opportunity;

import com.ramadanlink.ramadanlink.organisation.Organisation;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "opportunities")
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation_id", nullable = false)
    private Organisation organisation;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OpportunityType type;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private LocalDateTime endDateTime;

    @Column(nullable = false)
    private Integer volunteersNeeded;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OpportunityStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Opportunity() {
    }

    public Opportunity(
            Organisation organisation,
            String title,
            String description,
            OpportunityType type,
            String location,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            Integer volunteersNeeded
    ) {
        this.organisation = organisation;
        this.title = title;
        this.description = description;
        this.type = type;
        this.location = location;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.volunteersNeeded = volunteersNeeded;
        this.status = OpportunityStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = OpportunityStatus.OPEN;
        }
    }

    public Long getId() {
        return id;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public OpportunityType getType() {
        return type;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public Integer getVolunteersNeeded() {
        return volunteersNeeded;
    }

    public OpportunityStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(OpportunityStatus status) {
        this.status = status;
    }
}
