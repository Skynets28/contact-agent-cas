package com.cas.contact_agent_cas.conversation.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentMessageRepository extends JpaRepository<AgentMessage, UUID> {

    List<AgentMessage> findByConversationIdOrderByCreatedAtAsc(UUID conversationId);

    long countByConversationIpHashAndCreatedAtAfter(String ipHash, Instant since);
}
