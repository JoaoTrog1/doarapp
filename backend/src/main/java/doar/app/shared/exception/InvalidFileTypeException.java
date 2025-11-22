package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public class InvalidFileTypeException extends ApiBusinessException {

    private static final String ERROR_CODE = "INVALID_FILE_TYPE";
    private static final HttpStatus STATUS = HttpStatus.BAD_REQUEST;

    public InvalidFileTypeException(String message) {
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