package com.cas.contact_agent_cas.lead.application.service;

import com.cas.contact_agent_cas.shared.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class LeadValidationService {

    public String normalizePhone(String phone) {
        String normalized = phone
                .replace(" ", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "");
        String digitsForValidation = normalized.startsWith("+") ? normalized.substring(1) : normalized;
        if (!digitsForValidation.matches("\\d{10,15}")) {
            throw new ApiException(
                    "VALIDATION_ERROR",
                    "El telefono debe contener entre 10 y 15 digitos.",
                    HttpStatus.BAD_REQUEST
            );
        }
        return normalized;
    }
}
