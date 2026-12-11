
package com.ramadanlink.ramadanlink.organisation;

import com.ramadanlink.ramadanlink.organisation.dto.OrganisationResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/organisations")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class OrganisationAdminController {

    private final OrganisationService organisationService;

    public OrganisationAdminController(
            OrganisationService organisationService
    ) {
        this.organisationService = organisationService;
    }

    @GetMapping
    public List<OrganisationResponse> getAllOrganisations() {
        return organisationService.getAllOrganisations();
    }

    @GetMapping("/pending")
    public List<OrganisationResponse> getPendingOrganisations() {
        return organisationService.getPendingOrganisations();
    }

    @PatchMapping("/{id}/approve")
    public OrganisationResponse approveOrganisation(
            @PathVariable Long id
    ) {
        return organisationService.approveOrganisation(id);
    }

    @PatchMapping("/{id}/reject")
    public OrganisationResponse rejectOrganisation(
            @PathVariable Long id
    ) {
        return organisationService.rejectOrganisation(id);
    }
}
