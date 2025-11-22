package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public class ImagesExceededException extends ApiBusinessException {

    private static final String ERROR_CODE = "MAX_IMAGES";
    private static final HttpStatus STATUS = HttpStatus.BAD_REQUEST;

    public ImagesExceededException(String message) {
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