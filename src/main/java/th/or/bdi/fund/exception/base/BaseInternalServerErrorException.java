package th.or.bdi.fund.exception.base;

public class BaseInternalServerErrorException extends RuntimeException implements BaseAppException {
    private final String message;
    private final Object[] args;

    public BaseInternalServerErrorException() {
        this.message = "Internal Server Error";
        this.args = null;
    }

    public BaseInternalServerErrorException(String message) {
        this.message = message;
        this.args = null;
    }

    public BaseInternalServerErrorException(String message, Object... args) {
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
