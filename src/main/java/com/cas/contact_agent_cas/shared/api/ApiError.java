package com.cas.contact_agent_cas.shared.api;

import java.util.List;

public record ApiError(
        String code,
        String message,
        List<ApiFieldError> details,
        String requestId
) {
}
