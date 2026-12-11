
package com.ramadanlink.ramadanlink.organisation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganisationRepository
        extends JpaRepository<Organisation, Long> {

    Optional<Organisation> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<Organisation> findAllByOrderByCreatedAtDesc();

    List<Organisation> findAllByStatusOrderByCreatedAtAsc(
        OrganisationStatus status
    );
}
