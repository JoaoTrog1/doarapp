package doar.app.shared.exception;

import doar.app.shared.dto.ApiResponseDTO;
import doar.app.shared.dto.ErrorDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiBusinessException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleApiBusinessException(ApiBusinessException ex, ServletWebRequest request) {
        return createErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage(), request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleValidationExceptions(MethodArgumentNotValidException ex, ServletWebRequest request) {
        Map<String, String> details = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

        return createErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Data provided is invalid.", request.getRequest().getRequestURI(), details);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleBadCredentials(BadCredentialsException ex, ServletWebRequest request) {
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS", "Invalid credentials.", request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleDataIntegrity(DataIntegrityViolationException ex, ServletWebRequest request) {
        return createErrorResponse(HttpStatus.CONFLICT, "DATA_INTEGRITY", "Violation of data integrity constraint.", request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleInsufficientAuthentication(InsufficientAuthenticationException ex, ServletWebRequest request) {
        String message = "Authentication is required to access this resource.";
        return createErrorResponse(HttpStatus.UNAUTHORIZED, "INSUFFICIENT_AUTHENTICATION", message, request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleAccessDenied(AccessDeniedException ex, ServletWebRequest request) {
        String message = "Access denied. You do not have permission to perform this action.";
        return createErrorResponse(HttpStatus.FORBIDDEN, "ACCESS_DENIED", message, request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleUnreadable(HttpMessageNotReadableException ex, ServletWebRequest request) {
        return createErrorResponse(HttpStatus.BAD_REQUEST, "UNREADABLE_JSON", "Poorly formatted JSON data.", request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleMissingParams(MissingServletRequestParameterException ex, ServletWebRequest request) {
        String message = String.format("The '%s' parameter is required.", ex.getParameterName());
        return createErrorResponse(HttpStatus.BAD_REQUEST, "MISSING_PARAMETER", message, request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleNoResourceFound(NoResourceFoundException ex, ServletWebRequest request) {
        String message = String.format("The requested resource '%s' was not found.", ex.getResourcePath());
        return createErrorResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message, request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleMaxSizeException(MaxUploadSizeExceededException ex, ServletWebRequest request) {
        String message = "The file exceeds the maximum allowed size.";
        return createErrorResponse(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_SIZE_EXCEEDED", message, request.getRequest().getRequestURI(), null);
    }

    @ExceptionHandler(AccountNotConfirmedException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleAccountNotConfirmed(AccountNotConfirmedException ex, ServletWebRequest request) {
        Map<String, String> details = Map.of("email", ex.getEmail());
        return createErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage(), request.getRequest().getRequestURI(), details);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleIllegalArgument(IllegalArgumentException ex, ServletWebRequest request) {
        String message = ex.getMessage();

        return createErrorResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_ARGUMENT",
                message,
                request.getRequest().getRequestURI(),
                null
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleIllegalState(IllegalStateException ex, ServletWebRequest request) {
        String message = ex.getMessage();

        return createErrorResponse(
                HttpStatus.CONFLICT,
                "STATE_CONFLICT",
                message,
                request.getRequest().getRequestURI(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleAll(Exception ex, ServletWebRequest request) {
        log.error("Internal server error: {}", ex.getMessage(), ex);
        String message = "An unexpected internal server error occurred. Please try again later.";
        return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", message, request.getRequest().getRequestURI(), null);
    }

    private ResponseEntity<ApiResponseDTO<Object>> createErrorResponse(HttpStatus status, String errorCode, String message, String path, Object details) {
        ErrorDTO error = new ErrorDTO(status.value(), errorCode, path, details);
        ApiResponseDTO<Object> apiResponse = ApiResponseDTO.error(error, message);
        return new ResponseEntity<>(apiResponse, status);
    }
}