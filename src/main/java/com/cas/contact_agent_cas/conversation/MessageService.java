package com.cas.contact_agent_cas.conversation;

import com.cas.contact_agent_cas.shared.ConversationState;
import com.cas.contact_agent_cas.shared.MessageRole;
import com.cas.contact_agent_cas.llm.AgentTurnResult;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class MessageService {

    private final AgentMessageRepository messageRepository;

    public MessageService(AgentMessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public AgentMessage saveAssistantMessage(
            AgentConversation conversation,
            String content,
            ConversationState stateAfterMessage,
            Instant createdAt
    ) {
        AgentMessage message = new AgentMessage();
        message.setId(UUID.randomUUID());
        message.setConversation(conversation);
        message.setRole(MessageRole.ASSISTANT);
        message.setContent(content);
        message.setStateAfterMessage(stateAfterMessage);
        message.setBlockedByLimit(false);
        message.setCreatedAt(createdAt);
        return messageRepository.save(message);
    }

    public AgentMessage saveAssistantMessage(
            AgentConversation conversation,
            AgentTurnResult result,
            Instant createdAt
    ) {
        AgentMessage message = new AgentMessage();
        message.setId(UUID.randomUUID());
        message.setConversation(conversation);
        message.setRole(MessageRole.ASSISTANT);
        message.setContent(result.reply());
        message.setRawModelResponse(result.rawModelResponse());
        message.setStateAfterMessage(result.state());
        message.setPrimaryCategory(result.primaryCategory());
        message.setLeadIntent(result.leadIntent());
        message.setModelName(result.modelName());
        message.setBlockedByLimit(false);
        message.setCreatedAt(createdAt);
        return messageRepository.save(message);
    }

    public AgentMessage saveUserMessage(
            AgentConversation conversation,
            String content,
            ConversationState stateAfterMessage,
            Instant createdAt
    ) {
        AgentMessage message = new AgentMessage();
        message.setId(UUID.randomUUID());
        message.setConversation(conversation);
        message.setRole(MessageRole.USER);
        message.setContent(content);
        message.setStateAfterMessage(stateAfterMessage);
        message.setBlockedByLimit(false);
        message.setCreatedAt(createdAt);
        return messageRepository.save(message);
    }

    public List<AgentMessage> findMessages(UUID conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }
}
