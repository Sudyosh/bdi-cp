package th.or.bdi.fund.exception.base;

public class BaseNotFoundException extends RuntimeException implements BaseAppException {

    private final String message;
    private final Object[] args;

    public BaseNotFoundException() {
        this.message = "Not Found";
        this.args = null;
    }

    public BaseNotFoundException(String message) {
        this.message = message;
        this.args = null;
    }

    public BaseNotFoundException(String message, Object... args) {
        this.message = message;
        this.args = args;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Object[] getArgs() {
        return args;
    }

}
