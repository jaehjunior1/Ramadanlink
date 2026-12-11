
package com.ramadanlink.ramadanlink.application;

import com.ramadanlink.ramadanlink.application.dto.ApplicationRequest;
import com.ramadanlink.ramadanlink.application.dto.ApplicationResponse;
import com.ramadanlink.ramadanlink.opportunity.Opportunity;
import com.ramadanlink.ramadanlink.opportunity.OpportunityRepository;
import com.ramadanlink.ramadanlink.opportunity.OpportunityStatus;
import com.ramadanlink.ramadanlink.organisation.Organisation;
import com.ramadanlink.ramadanlink.organisation.OrganisationRepository;
import com.ramadanlink.ramadanlink.user.User;
import com.ramadanlink.ramadanlink.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            OpportunityRepository opportunityRepository,
            UserRepository userRepository,
            OrganisationRepository organisationRepository
    ) {
        this.applicationRepository = applicationRepository;
        this.opportunityRepository = opportunityRepository;
        this.userRepository = userRepository;
        this.organisationRepository = organisationRepository;
    }

    @Transactional
    public ApplicationResponse apply(
            Long opportunityId,
            Long volunteerId,
            ApplicationRequest request
    ) {
        User volunteer = userRepository.findById(volunteerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Volunteer not found"
            ));

        if (!"VOLUNTEER".equals(volunteer.getRole().name())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Only volunteers can apply"
            );
        }

        Opportunity opportunity = opportunityRepository.findById(opportunityId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Opportunity not found"
            ));

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "This opportunity is closed"
            );
        }

        if (!opportunity.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This opportunity has already started"
            );
        }

        if (applicationRepository.existsByOpportunity_IdAndVolunteer_Id(
                opportunityId, volunteerId
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "You have already applied for this opportunity"
            );
        }

        VolunteerApplication application = new VolunteerApplication(
            opportunity,
            volunteer,
            request == null ? null : request.message()
        );

        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(Long volunteerId) {
        return applicationRepository
            .findAllByVolunteer_IdOrderByCreatedAtDesc(volunteerId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getOpportunityApplications(
            Long opportunityId,
            Long organisationUserId
    ) {
        verifyOpportunityOwnership(opportunityId, organisationUserId);

        return applicationRepository
            .findAllByOpportunity_IdOrderByCreatedAtDesc(opportunityId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public ApplicationResponse accept(
            Long applicationId,
            Long organisationUserId
    ) {
        VolunteerApplication application =
            getApplicationAndVerifyOwner(applicationId, organisationUserId);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only pending applications can be accepted"
            );
        }

        long acceptedCount =
            applicationRepository.countByOpportunity_IdAndStatus(
                application.getOpportunity().getId(),
                ApplicationStatus.ACCEPTED
            );

        if (acceptedCount >= application.getOpportunity().getVolunteersNeeded()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This opportunity has reached its volunteer capacity"
            );
        }

        application.setStatus(ApplicationStatus.ACCEPTED);

        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    public ApplicationResponse reject(
            Long applicationId,
            Long organisationUserId
    ) {
        VolunteerApplication application =
            getApplicationAndVerifyOwner(applicationId, organisationUserId);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Only pending applications can be rejected"
            );
        }

        application.setStatus(ApplicationStatus.REJECTED);

        return toResponse(applicationRepository.save(application));
    }

    private VolunteerApplication getApplicationAndVerifyOwner(
            Long applicationId,
            Long organisationUserId
    ) {
        VolunteerApplication application =
            applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Application not found"
                ));

        verifyOpportunityOwnership(
            application.getOpportunity().getId(),
            organisationUserId
        );

        return application;
    }

    private void verifyOpportunityOwnership(
            Long opportunityId,
            Long organisationUserId
    ) {
        Organisation organisation = organisationRepository
            .findByUserId(organisationUserId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Organisation profile not found"
            ));

        boolean ownsOpportunity = opportunityRepository
            .findByIdAndOrganisation_User_Id(
                opportunityId,
                organisation.getUser().getId()
            )
            .isPresent();

        if (!ownsOpportunity) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You do not own this opportunity"
            );
        }
    }

    private ApplicationResponse toResponse(
            VolunteerApplication application
    ) {
        User volunteer = application.getVolunteer();
        Opportunity opportunity = application.getOpportunity();

        return new ApplicationResponse(
            application.getId(),
            opportunity.getId(),
            opportunity.getTitle(),
            volunteer.getId(),
            volunteer.getFullName(),
            volunteer.getEmail(),
            application.getMessage(),
            application.getStatus(),
            application.getCreatedAt()
        );
    }
}
