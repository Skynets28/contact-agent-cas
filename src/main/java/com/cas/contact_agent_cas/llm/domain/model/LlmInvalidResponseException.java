package com.cas.contact_agent_cas.llm.domain.model;

public class LlmInvalidResponseException extends RuntimeException {

    public LlmInvalidResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
