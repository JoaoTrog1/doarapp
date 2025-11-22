package doar.app.shared.exception;

import org.springframework.http.HttpStatus;


public class TooManyRequestsException extends ApiBusinessException {

    private static final String ERROR_CODE = "TOO_MANY_REQUESTS";
    private static final HttpStatus STATUS = HttpStatus.TOO_MANY_REQUESTS;

    public TooManyRequestsException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return STATUS;
    }

    @Override
    public String getErrorCode() {
        return ERROR_CODE;
    }
}