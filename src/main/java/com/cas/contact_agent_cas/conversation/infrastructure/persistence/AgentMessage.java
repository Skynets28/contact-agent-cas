package com.cas.contact_agent_cas.conversation.infrastructure.persistence;

import com.cas.contact_agent_cas.conversation.domain.enums.AgentCategory;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.domain.enums.LeadIntent;
import com.cas.contact_agent_cas.conversation.domain.enums.MessageRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "agent_messages")
public class AgentMessage {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private AgentConversation conversation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MessageRole role;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_model_response", columnDefinition = "jsonb")
    private String rawModelResponse;

    @Enumerated(EnumType.STRING)
    @Column(name = "state_after_message", length = 50)
    private ConversationState stateAfterMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_category", length = 80)
    private AgentCategory primaryCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "lead_intent", length = 20)
    private LeadIntent leadIntent;

    @Column(name = "token_input_count")
    private Integer tokenInputCount;

    @Column(name = "token_output_count")
    private Integer tokenOutputCount;

    @Column(name = "model_name", length = 80)
    private String modelName;

    @Column(name = "blocked_by_limit", nullable = false)
    private boolean blockedByLimit;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public AgentMessage() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public AgentConversation getConversation() {
        return conversation;
    }

    public void setConversation(AgentConversation conversation) {
        this.conversation = conversation;
    }

    public MessageRole getRole() {
        return role;
    }

    public void setRole(MessageRole role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRawModelResponse() {
        return rawModelResponse;
    }

    public void setRawModelResponse(String rawModelResponse) {
        this.rawModelResponse = rawModelResponse;
    }

    public ConversationState getStateAfterMessage() {
        return stateAfterMessage;
    }

    public void setStateAfterMessage(ConversationState stateAfterMessage) {
        this.stateAfterMessage = stateAfterMessage;
    }

    public AgentCategory getPrimaryCategory() {
        return primaryCategory;
    }

    public void setPrimaryCategory(AgentCategory primaryCategory) {
        this.primaryCategory = primaryCategory;
    }

    public LeadIntent getLeadIntent() {
        return leadIntent;
    }

    public void setLeadIntent(LeadIntent leadIntent) {
        this.leadIntent = leadIntent;
    }

    public Integer getTokenInputCount() {
        return tokenInputCount;
    }

    public void setTokenInputCount(Integer tokenInputCount) {
        this.tokenInputCount = tokenInputCount;
    }

    public Integer getTokenOutputCount() {
        return tokenOutputCount;
    }

    public void setTokenOutputCount(Integer tokenOutputCount) {
        this.tokenOutputCount = tokenOutputCount;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public boolean isBlockedByLimit() {
        return blockedByLimit;
    }

    public void setBlockedByLimit(boolean blockedByLimit) {
        this.blockedByLimit = blockedByLimit;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
