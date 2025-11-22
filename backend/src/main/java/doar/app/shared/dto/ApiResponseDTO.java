package doar.app.shared.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponseDTO<T>(
        boolean success,
        Instant timestamp,
        String message,
        T data,
        ErrorDTO error
) {

    public ApiResponseDTO {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    public static <T> ApiResponseDTO<T> success(T data, String message) {
        return new ApiResponseDTO<>(true, Instant.now(), message, data, null);
    }

    public static <T> ApiResponseDTO<T> success(String message) {
        return new ApiResponseDTO<>(true, Instant.now(), message, null, null);
    }

    public static <T> ApiResponseDTO<T> error(ErrorDTO error, String message) {
        return new ApiResponseDTO<>(false, Instant.now(), message, null, error);
    }

    public static ResponseEntity<ApiResponseDTO<Object>> badRequest(ErrorDTO error, String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(error, message));
    }

    public static ResponseEntity<ApiResponseDTO<Object>> notFound(ErrorDTO error, String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(error, message));
    }

    public static <T> ResponseEntity<ApiResponseDTO<T>> ok(T data, String message) {
        ApiResponseDTO<T> response = success(data, message);
        return ResponseEntity.ok(response);
    }

    public static <T> ResponseEntity<ApiResponseDTO<T>> ok(String message) {
        ApiResponseDTO<T> response = success(message);
        return ResponseEntity.ok(response);
    }

    public static <T> ResponseEntity<ApiResponseDTO<T>> created(T data, String message) {
        ApiResponseDTO<T> response = success(data, message);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
