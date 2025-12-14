package th.or.bdi.fund.exception.base;

public class BaseForbiddenException extends RuntimeException implements BaseAppException {

    private final String message;
    private final Object[] args;

    public BaseForbiddenException() {
        this.message = "No Permission";
        this.args = null;
    }

    public BaseForbiddenException(String message) {
        this.message = message;
        this.args = null;
    }

    public BaseForbiddenException(String message, Object... args) {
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
