package com.cas.contact_agent_cas.lead.infrastructure.persistence;

import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.lead.domain.enums.LeadSource;
import com.cas.contact_agent_cas.lead.domain.enums.LeadStatus;
import com.cas.contact_agent_cas.lead.domain.enums.PreferredContactChannel;
import com.cas.contact_agent_cas.lead.domain.enums.UrgencyLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "leads")
public class Lead {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private LeadSource source;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private LeadStatus status;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 180)
    private String company;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 50)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_contact_channel", length = 50)
    private PreferredContactChannel preferredContactChannel;

    @Column(name = "preferred_contact_time", length = 120)
    private String preferredContactTime;

    @Column(name = "project_location", length = 180)
    private String projectLocation;

    @Column(name = "customer_type", length = 80)
    private String customerType;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private UrgencyLevel urgency;

    @Column(name = "detected_service", length = 120)
    private String detectedService;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_category", length = 80)
    private AgentCategory primaryCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "secondary_category", length = 80)
    private AgentCategory secondaryCategory;

    @Column(name = "initial_message", columnDefinition = "text")
    private String initialMessage;

    @Column(columnDefinition = "text")
    private String summary;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "privacy_consent", nullable = false)
    private boolean privacyConsent;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Lead() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public LeadSource getSource() {
        return source;
    }

    public void setSource(LeadSource source) {
        this.source = source;
    }

    public UUID getConversationId() {
        return conversationId;
    }

    public void setConversationId(UUID conversationId) {
        this.conversationId = conversationId;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public PreferredContactChannel getPreferredContactChannel() {
        return preferredContactChannel;
    }

    public void setPreferredContactChannel(PreferredContactChannel preferredContactChannel) {
        this.preferredContactChannel = preferredContactChannel;
    }

    public String getPreferredContactTime() {
        return preferredContactTime;
    }

    public void setPreferredContactTime(String preferredContactTime) {
        this.preferredContactTime = preferredContactTime;
    }

    public String getProjectLocation() {
        return projectLocation;
    }

    public void setProjectLocation(String projectLocation) {
        this.projectLocation = projectLocation;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public void setUrgency(UrgencyLevel urgency) {
        this.urgency = urgency;
    }

    public String getDetectedService() {
        return detectedService;
    }

    public void setDetectedService(String detectedService) {
        this.detectedService = detectedService;
    }

    public AgentCategory getPrimaryCategory() {
        return primaryCategory;
    }

    public void setPrimaryCategory(AgentCategory primaryCategory) {
        this.primaryCategory = primaryCategory;
    }

    public AgentCategory getSecondaryCategory() {
        return secondaryCategory;
    }

    public void setSecondaryCategory(AgentCategory secondaryCategory) {
        this.secondaryCategory = secondaryCategory;
    }

    public String getInitialMessage() {
        return initialMessage;
    }

    public void setInitialMessage(String initialMessage) {
        this.initialMessage = initialMessage;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isPrivacyConsent() {
        return privacyConsent;
    }

    public void setPrivacyConsent(boolean privacyConsent) {
        this.privacyConsent = privacyConsent;
    }

    public Instant getNotifiedAt() {
        return notifiedAt;
    }

    public void setNotifiedAt(Instant notifiedAt) {
        this.notifiedAt = notifiedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
