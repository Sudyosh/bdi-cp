package th.or.bdi.fund.service.currentuser;

import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import th.or.bdi.fund.config.security.CustomUserPrincipal;
import th.or.bdi.fund.exception.InsufficientRoleException;

/**
 * Service สำหรับจัดการข้อมูล current user และ role checking
 */
@Service
public class CurrentUserService {

    /**
     * ดึงข้อมูล current user principal
     * 
     * @return CustomUserPrincipal หรือ null ถ้าไม่มี authentication
     */
    public CustomUserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal) {
            return (CustomUserPrincipal) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * ดึงข้อมูล current user ID
     * 
     * @return user ID หรือ null ถ้าไม่มี authentication
     */
    public Long getCurrentUserId() {
        CustomUserPrincipal user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * ดึงข้อมูล current user username
     * 
     * @return username หรือ null ถ้าไม่มี authentication
     */
    public String getCurrentUsername() {
        CustomUserPrincipal user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    /**
     * ดึงข้อมูล roles ของ current user
     * 
     * @return Set ของ roles หรือ empty set ถ้าไม่มี authentication
     */
    public Set<String> getCurrentUserRoles() {
        CustomUserPrincipal user = getCurrentUser();
        return user != null ? user.getRoles() : Set.of();
    }

    /**
     * ตรวจสอบว่า current user มี role ที่กำหนดหรือไม่
     * 
     * @param role role ที่ต้องการตรวจสอบ
     * @return true ถ้ามี role, false ถ้าไม่มี
     */
    public boolean hasRole(String role) {
        CustomUserPrincipal user = getCurrentUser();
        return user != null && user.hasRole(role);
    }

    /**
     * ตรวจสอบว่า current user มี role ใด role หนึ่งในรายการที่กำหนดหรือไม่ (OR
     * logic)
     * 
     * @param roles array ของ roles ที่ต้องการตรวจสอบ
     * @return true ถ้ามี role ใด role หนึ่ง, false ถ้าไม่มี
     */
    public boolean hasAnyRole(String... roles) {
        CustomUserPrincipal user = getCurrentUser();
        if (user == null) {
            return false;
        }

        for (String role : roles) {
            if (user.hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    /**
     * ตรวจสอบว่า current user มี role ทั้งหมดในรายการที่กำหนดหรือไม่ (AND logic)
     * 
     * @param roles array ของ roles ที่ต้องการตรวจสอบ
     * @return true ถ้ามี role ทั้งหมด, false ถ้าไม่มี
     */
    public boolean hasAllRoles(String... roles) {
        CustomUserPrincipal user = getCurrentUser();
        if (user == null) {
            return false;
        }

        for (String role : roles) {
            if (!user.hasRole(role)) {
                return false;
            }
        }
        return true;
    }

    /**
     * ตรวจสอบ role และ throw exception ถ้าไม่มีสิทธิ์
     * 
     * @param roles      roles ที่ต้องการ
     * @param requireAll true สำหรับ AND logic, false สำหรับ OR logic
     * @throws InsufficientRoleException ถ้าไม่มีสิทธิ์
     */
    public void requireRoles(String[] roles, boolean requireAll) {
        if (roles == null || roles.length == 0) {
            return; // ไม่มี role requirement
        }

        CustomUserPrincipal user = getCurrentUser();
        if (user == null) {
            throw new InsufficientRoleException("Authentication required");
        }

        boolean hasPermission;
        if (requireAll) {
            hasPermission = hasAllRoles(roles);
        } else {
            hasPermission = hasAnyRole(roles);
        }

        if (!hasPermission) {
            String userRoles = String.join(", ", user.getRoles());
            String requiredRoles = String.join(requireAll ? " AND " : " OR ", roles);
            throw new InsufficientRoleException(requiredRoles, userRoles);
        }
    }
}
