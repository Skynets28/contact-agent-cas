package com.cas.contact_agent_cas.shared.error;

import com.cas.contact_agent_cas.shared.api.ApiError;
import com.cas.contact_agent_cas.shared.api.ApiFieldError;
import com.cas.contact_agent_cas.shared.api.ApiResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiResponse<Void>> handleApiException(ApiException exception) {
        ApiError error = new ApiError(
                exception.getCode(),
                exception.getMessage(),
                List.of(),
                requestId()
        );
        return ResponseEntity.status(exception.getStatus()).body(ApiResponse.error(error));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException exception) {
        List<ApiFieldError> details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toFieldError)
                .toList();
        ApiError error = new ApiError(
                "VALIDATION_ERROR",
                "Hay campos invalidos o incompletos.",
                details,
                requestId()
        );
        return ResponseEntity.badRequest().body(ApiResponse.error(error));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ApiResponse<Void>> handleMethodValidation() {
        ApiError error = new ApiError(
                "VALIDATION_ERROR",
                "Hay campos invalidos o incompletos.",
                List.of(),
                requestId()
        );
        return ResponseEntity.badRequest().body(ApiResponse.error(error));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        ApiFieldError detail = new ApiFieldError(
                exception.getName(),
                "El valor no tiene el formato esperado."
        );
        ApiError error = new ApiError(
                "VALIDATION_ERROR",
                "Hay campos invalidos o incompletos.",
                List.of(detail),
                requestId()
        );
        return ResponseEntity.badRequest().body(ApiResponse.error(error));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> handleUnexpected() {
        ApiError error = new ApiError(
                "INTERNAL_ERROR",
                "Ocurrio un error interno.",
                List.of(),
                requestId()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(error));
    }

    private ApiFieldError toFieldError(FieldError error) {
        return new ApiFieldError(error.getField(), error.getDefaultMessage());
    }

    private String requestId() {
        return "req_" + UUID.randomUUID();
    }
}
