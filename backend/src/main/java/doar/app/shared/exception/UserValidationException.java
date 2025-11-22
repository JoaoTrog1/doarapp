package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public class UserValidationException extends ApiBusinessException {

    private final String errorCode;
    private static final HttpStatus STATUS = HttpStatus.FORBIDDEN;

    public UserValidationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    @Override
    public HttpStatus getStatus() {
        return STATUS;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}