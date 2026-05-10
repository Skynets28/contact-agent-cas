package com.cas.contact_agent_cas.lead.api.controller;

import com.cas.contact_agent_cas.lead.api.dto.ContactLeadResponse;
import com.cas.contact_agent_cas.lead.api.dto.CreateContactLeadRequest;
import com.cas.contact_agent_cas.lead.application.service.LeadService;
import com.cas.contact_agent_cas.shared.api.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping("/leads")
    public ResponseEntity<ApiResponse<ContactLeadResponse>> createLead(
            @Valid @RequestBody CreateContactLeadRequest request
    ) {
        ContactLeadResponse response = leadService.createFromContactForm(request);
        return ResponseEntity
                .created(URI.create("/api/contact/leads/" + response.leadId()))
                .body(ApiResponse.success(response));
    }
}
