package com.cas.contact_agent_cas.conversation.infrastructure.persistence;

import com.cas.contact_agent_cas.conversation.domain.enums.ConversationState;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentConversationRepository extends JpaRepository<AgentConversation, UUID> {

    Optional<AgentConversation> findFirstBySessionIdAndStateInAndExpiresAtAfter(
            String sessionId,
            Collection<ConversationState> states,
            Instant now
    );

    long countByIpHashAndCreatedAtAfter(String ipHash, Instant since);

    long countBySessionIdAndStateInAndExpiresAtAfter(
            String sessionId,
            Collection<ConversationState> states,
            Instant now
    );
}
