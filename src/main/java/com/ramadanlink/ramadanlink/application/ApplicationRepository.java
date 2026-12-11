
package com.ramadanlink.ramadanlink.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository
        extends JpaRepository<VolunteerApplication, Long> {

    boolean existsByOpportunity_IdAndVolunteer_Id(
        Long opportunityId,
        Long volunteerId
    );

    List<VolunteerApplication> findAllByVolunteer_IdOrderByCreatedAtDesc(
        Long volunteerId
    );

    List<VolunteerApplication> findAllByOpportunity_IdOrderByCreatedAtDesc(
        Long opportunityId
    );

    Optional<VolunteerApplication> findByIdAndOpportunity_Id(
        Long applicationId,
        Long opportunityId
    );

    long countByOpportunity_IdAndStatus(
        Long opportunityId,
        ApplicationStatus status
    );
}
