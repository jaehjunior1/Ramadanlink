
package com.ramadanlink.ramadanlink.organisation;

import com.ramadanlink.ramadanlink.organisation.dto.OrganisationRequest;
import com.ramadanlink.ramadanlink.organisation.dto.OrganisationResponse;
import com.ramadanlink.ramadanlink.user.Role;
import com.ramadanlink.ramadanlink.user.User;
import com.ramadanlink.ramadanlink.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrganisationService {

    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;

    public OrganisationService(
            OrganisationRepository organisationRepository,
            UserRepository userRepository
    ) {
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrganisationResponse createProfile(
            Long userId,
            OrganisationRequest request
    ) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found"
            ));

        if (user.getRole() != Role.ORGANISATION) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only organisation accounts can create organisation profiles"
            );
        }

        if (organisationRepository.existsByUserId(userId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "This organisation account already has a profile"
            );
        }

        Organisation organisation = new Organisation(
            user,
            request.name().trim(),
            request.description().trim(),
            request.contactEmail().trim().toLowerCase(),
            request.phone() == null ? null : request.phone().trim(),
            request.location().trim()
        );

        return toResponse(organisationRepository.save(organisation));
    }

    @Transactional(readOnly = true)
    public OrganisationResponse getMyProfile(Long userId) {
        Organisation organisation = organisationRepository
            .findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Organisation profile not found"
            ));

        return toResponse(organisation);
    }

    @Transactional(readOnly = true)
    public List<OrganisationResponse> getAllOrganisations() {
        return organisationRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<OrganisationResponse> getPendingOrganisations() {
        return organisationRepository
            .findAllByStatusOrderByCreatedAtAsc(
                OrganisationStatus.PENDING
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public OrganisationResponse approveOrganisation(Long id) {
        Organisation organisation = findOrganisation(id);

        organisation.setStatus(OrganisationStatus.APPROVED);

        return toResponse(organisationRepository.save(organisation));
    }

    @Transactional
    public OrganisationResponse rejectOrganisation(Long id) {
        Organisation organisation = findOrganisation(id);

        organisation.setStatus(OrganisationStatus.REJECTED);

        return toResponse(organisationRepository.save(organisation));
    }

    private Organisation findOrganisation(Long id) {
        return organisationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Organisation not found"
            ));
    }

    private OrganisationResponse toResponse(Organisation organisation) {
        return new OrganisationResponse(
            organisation.getId(),
            organisation.getUser().getId(),
            organisation.getUser().getFullName(),
            organisation.getName(),
            organisation.getDescription(),
            organisation.getContactEmail(),
            organisation.getPhone(),
            organisation.getLocation(),
            organisation.getStatus().name(),
            organisation.getCreatedAt()
        );
    }
}
