package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public abstract class ApiBusinessException extends RuntimeException {

    public ApiBusinessException(String message) {
        super(message);
    }

    public abstract HttpStatus getStatus();
    public abstract String getErrorCode();
}