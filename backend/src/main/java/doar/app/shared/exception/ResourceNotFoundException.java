package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiBusinessException {

    private static final String ERROR_CODE = "RESOURCE_NOT_FOUND";
    private static final HttpStatus STATUS = HttpStatus.NOT_FOUND;

    public ResourceNotFoundException(String message) {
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
