package th.or.bdi.fund.config.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation สำหรับกำหนด role ที่ต้องการในการเข้าถึง endpoint
 * สามารถกำหนดได้หลาย role โดยใช้ OR logic (มี role ใด role หนึ่งก็ผ่าน)
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    /**
     * Array ของ role ที่อนุญาตให้เข้าถึง endpoint
     * 
     * @return array ของ role names
     */
    String[] value() default {};

    /**
     * กำหนดว่าต้องมี role ทั้งหมดหรือไม่ (AND logic)
     * false = OR logic (มี role ใด role หนึ่งก็ผ่าน)
     * true = AND logic (ต้องมี role ทั้งหมด)
     * 
     * @return true ถ้าต้องการ AND logic, false สำหรับ OR logic
     */
    boolean requireAll() default false;
}
