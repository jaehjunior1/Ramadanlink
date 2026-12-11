package com.ramadanlink.ramadanlink.opportunity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpportunityRepository
        extends JpaRepository<Opportunity, Long> {

    List<Opportunity> findAllByStatusOrderByStartDateTimeAsc(
        OpportunityStatus status
    );

    List<Opportunity> findAllByOrganisation_User_IdOrderByCreatedAtDesc(
        Long userId
    );

    java.util.Optional<Opportunity> findByIdAndOrganisation_User_Id(
        Long id,
        Long userId
    );
}