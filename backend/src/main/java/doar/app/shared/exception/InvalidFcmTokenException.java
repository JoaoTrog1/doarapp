package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public class InvalidFcmTokenException extends ApiBusinessException {

    private static final String ERROR_CODE = "FCM_SEND_ERROR";
    private static final HttpStatus STATUS = HttpStatus.INTERNAL_SERVER_ERROR;

    public InvalidFcmTokenException(String message) {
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