package doar.app.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

public class AccountNotConfirmedException extends ApiBusinessException {

    @Getter
    private final String email;
    private static final String ERROR_CODE = "ACCOUNT_NOT_CONFIRMED";
    private static final HttpStatus STATUS = HttpStatus.FORBIDDEN;

    public AccountNotConfirmedException(String message, String email) {
        super("Account not confirmed.");
        this.email = email;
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





