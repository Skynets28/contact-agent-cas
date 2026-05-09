package com.cas.contact_agent_cas.lead;

import com.cas.contact_agent_cas.lead.dto.ContactLeadResponse;
import com.cas.contact_agent_cas.lead.dto.CreateContactLeadRequest;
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
public class ContactFormController {

    private final LeadService leadService;

    public ContactFormController(LeadService leadService) {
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
