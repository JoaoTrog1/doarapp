package doar.app.shared.exception;

import org.springframework.http.HttpStatus;

public class JwtException extends ApiBusinessException {

    private static final String ERROR_CODE = "INVALID_JWT";
    private static final HttpStatus STATUS = HttpStatus.UNAUTHORIZED;

    public JwtException(String message) {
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