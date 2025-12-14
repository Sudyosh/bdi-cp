package th.or.bdi.fund.exception.base;

public class BaseBadRequestException extends RuntimeException implements BaseAppException {

    private final String message;
    private final Object[] args;

    public BaseBadRequestException() {
        this.message = "Bad Request";
        this.args = null;
    }

    public BaseBadRequestException(String message) {
        this.message = message;
        this.args = null;
    }

    public BaseBadRequestException(String message, Object... args) {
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
