package com.cas.contact_agent_cas.conversation.application.service;

import com.cas.contact_agent_cas.conversation.api.dto.AgentMessageDto;
import com.cas.contact_agent_cas.conversation.api.dto.ConversationResponse;
import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentConversation;
import com.cas.contact_agent_cas.conversation.infrastructure.persistence.AgentMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ConversationMapper {

    public ConversationResponse toResponse(
            AgentConversation conversation,
            String visibleMessage,
            List<AgentMessage> messages
    ) {
        return new ConversationResponse(
                conversation.getId(),
                conversation.getState(),
                conversation.getPrimaryCategory(),
                conversation.getSecondaryCategory(),
                conversation.getLeadIntent(),
                visibleMessage,
                conversation.getMessageCount(),
                conversation.getExpiresAt(),
                isClosed(conversation.getState()),
                conversation.isContactRequired(),
                conversation.isSummaryGenerated(),
                messages.stream().map(this::toMessageDto).toList()
        );
    }

    private AgentMessageDto toMessageDto(AgentMessage message) {
        return new AgentMessageDto(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt()
        );
    }

    private boolean isClosed(ConversationState state) {
        return switch (state) {
            case LEAD_CAPTURED, CLOSED, ABANDONED, OUT_OF_SCOPE, MESSAGE_LIMIT_REACHED,
                    RATE_LIMIT_REACHED, CONVERSATION_EXPIRED -> true;
            default -> false;
        };
    }
}
