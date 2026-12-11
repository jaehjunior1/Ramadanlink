package com.ramadanlink.ramadanlink.opportunity;

import com.ramadanlink.ramadanlink.opportunity.dto.OpportunityRequest;
import com.ramadanlink.ramadanlink.opportunity.dto.OpportunityResponse;
import com.ramadanlink.ramadanlink.organisation.Organisation;
import com.ramadanlink.ramadanlink.organisation.OrganisationRepository;
import com.ramadanlink.ramadanlink.organisation.OrganisationStatus;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final OrganisationRepository organisationRepository;

    public OpportunityService(
            OpportunityRepository opportunityRepository,
            OrganisationRepository organisationRepository
    ) {
        this.opportunityRepository = opportunityRepository;
        this.organisationRepository = organisationRepository;
    }

    @Transactional
    public OpportunityResponse createOpportunity(
            Long userId,
            OpportunityRequest request
    ) {
        Organisation organisation = organisationRepository
            .findByUserId(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Organisation profile not found"
            ));

        if (organisation.getStatus() != OrganisationStatus.APPROVED) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Your organisation must be approved before creating opportunities"
            );
        }

        validateDates(request);

        Opportunity opportunity = new Opportunity(
            organisation,
            request.title().trim(),
            request.description().trim(),
            request.type(),
            request.location().trim(),
            request.startDateTime(),
            request.endDateTime(),
            request.volunteersNeeded()
        );

        return toResponse(opportunityRepository.save(opportunity));
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> getOpenOpportunities() {
        return opportunityRepository
            .findAllByStatusOrderByStartDateTimeAsc(
                OpportunityStatus.OPEN
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public OpportunityResponse getOpportunity(Long id) {
        Opportunity opportunity = opportunityRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Opportunity not found"
            ));

        return toResponse(opportunity);
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> getMyOpportunities(Long userId) {
        return opportunityRepository
            .findAllByOrganisation_User_IdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public OpportunityResponse closeOpportunity(Long userId, Long id) {
        Opportunity opportunity = opportunityRepository
            .findByIdAndOrganisation_User_Id(id, userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Opportunity not found for this organisation"
            ));

        opportunity.setStatus(OpportunityStatus.CLOSED);

        return toResponse(opportunityRepository.save(opportunity));
    }

    private void validateDates(OpportunityRequest request) {

        LocalDateTime now = LocalDateTime.now();

        if (!request.startDateTime().isAfter(now)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Opportunity start date must be in the future"
            );
        }

        if (!request.endDateTime().isAfter(request.startDateTime())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Opportunity end date must be after its start date"
            );
        }
    }

    private OpportunityResponse toResponse(Opportunity opportunity) {
        return new OpportunityResponse(
            opportunity.getId(),
            opportunity.getOrganisation().getId(),
            opportunity.getOrganisation().getName(),
            opportunity.getTitle(),
            opportunity.getDescription(),
            opportunity.getType().name(),
            opportunity.getLocation(),
            opportunity.getStartDateTime(),
            opportunity.getEndDateTime(),
            opportunity.getVolunteersNeeded(),
            opportunity.getStatus().name(),
            opportunity.getCreatedAt()
        );
    }
}