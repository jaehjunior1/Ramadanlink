
package com.ramadanlink.ramadanlink.organisation;

import com.ramadanlink.ramadanlink.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "organisations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_organisation_user",
            columnNames = "user_id"
        )
    }
)
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 150)
    private String contactEmail;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false, length = 200)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrganisationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Organisation() {
    }

    public Organisation(
            User user,
            String name,
            String description,
            String contactEmail,
            String phone,
            String location
    ) {
        this.user = user;
        this.name = name;
        this.description = description;
        this.contactEmail = contactEmail;
        this.phone = phone;
        this.location = location;
        this.status = OrganisationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = OrganisationStatus.PENDING;
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getPhone() {
        return phone;
    }

    public String getLocation() {
        return location;
    }

    public OrganisationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(OrganisationStatus status) {
        this.status = status;
    }
}
