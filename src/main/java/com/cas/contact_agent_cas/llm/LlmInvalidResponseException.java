package com.cas.contact_agent_cas.llm;

public class LlmInvalidResponseException extends RuntimeException {

    public LlmInvalidResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
