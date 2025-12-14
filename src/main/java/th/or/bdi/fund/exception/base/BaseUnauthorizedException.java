package th.or.bdi.fund.exception.base;

public class BaseUnauthorizedException extends RuntimeException implements BaseAppException {

    private final String message;
    private final Object[] args;

    public BaseUnauthorizedException() {
        this.message = "Unauthorized";
        this.args = null;
    }

    public BaseUnauthorizedException(String message) {
        this.message = message;
        this.args = null;
    }

    public BaseUnauthorizedException(String message, Object... args) {
        this.message = message;
        this.args = args;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public Object[] getArgs() {
        return args;
    }
}
