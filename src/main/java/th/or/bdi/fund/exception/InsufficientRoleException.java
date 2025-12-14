package th.or.bdi.fund.exception;

import th.or.bdi.fund.exception.base.BaseForbiddenException;

/**
 * Exception สำหรับกรณีที่ user ไม่มี role ที่เพียงพอในการเข้าถึง endpoint
 */
public class InsufficientRoleException extends BaseForbiddenException {

    public InsufficientRoleException(String message) {
        super(message);
    }

    public InsufficientRoleException(String message, Object... args) {
        super(message, args);
    }

    public InsufficientRoleException(String requiredRoles, String userRoles) {
        super("error.insufficient_role", requiredRoles, userRoles);
    }
}
