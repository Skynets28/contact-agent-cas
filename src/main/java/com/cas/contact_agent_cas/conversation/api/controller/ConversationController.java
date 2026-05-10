package com.cas.contact_agent_cas.conversation.api.controller;

import com.cas.contact_agent_cas.conversation.api.dto.ConversationResponse;
import com.cas.contact_agent_cas.conversation.api.dto.CreateConversationRequest;
import com.cas.contact_agent_cas.conversation.api.dto.SendAgentMessageRequest;
import com.cas.contact_agent_cas.conversation.application.service.ConversationService;
import com.cas.contact_agent_cas.lead.api.dto.AgentContactResponse;
import com.cas.contact_agent_cas.lead.api.dto.CaptureAgentContactRequest;
import com.cas.contact_agent_cas.privacy.application.service.IpHashService;
import com.cas.contact_agent_cas.shared.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/agent/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final IpHashService ipHashService;

    public ConversationController(
            ConversationService conversationService,
            IpHashService ipHashService
    ) {
        this.conversationService = conversationService;
        this.ipHashService = ipHashService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ConversationResponse>> createConversation(
            @Valid @RequestBody CreateConversationRequest request,
            HttpServletRequest httpRequest
    ) {
        ConversationResponse response = conversationService.createConversation(
                request.sessionId(),
                ipHashService.hashClientIp(httpRequest),
                ipHashService.hashUserAgent(httpRequest)
        );
        return ResponseEntity
                .created(URI.create("/api/agent/conversations/" + response.conversationId()))
                .body(ApiResponse.success(response));
    }

    @GetMapping("/{conversationId}")
    public ApiResponse<ConversationResponse> getConversation(
            @PathVariable UUID conversationId,
            @RequestParam @NotBlank String sessionId
    ) {
        return ApiResponse.success(conversationService.getConversation(conversationId, sessionId));
    }

    @PostMapping("/{conversationId}/messages")
    public ApiResponse<ConversationResponse> sendMessage(
            @PathVariable UUID conversationId,
            @Valid @RequestBody SendAgentMessageRequest request,
            HttpServletRequest httpRequest
    ) {
        ConversationResponse response = conversationService.sendMessage(
                conversationId,
                request.sessionId(),
                request.message(),
                ipHashService.hashClientIp(httpRequest)
        );
        return ApiResponse.success(response);
    }

    @PostMapping("/{conversationId}/contact")
    public ResponseEntity<ApiResponse<AgentContactResponse>> captureContact(
            @PathVariable UUID conversationId,
            @Valid @RequestBody CaptureAgentContactRequest request
    ) {
        AgentContactResponse response = conversationService.captureContact(conversationId, request);
        return ResponseEntity
                .created(URI.create("/api/contact/leads/" + response.leadId()))
                .body(ApiResponse.success(response));
    }
}
