package th.or.bdi.fund.domain.valueobject;

/**
 * Constants สำหรับ role names ที่ใช้ใน annotation
 * เนื่องจาก annotation ต้องใช้ constant values ที่ compile-time
 */
public final class RoleConstants {

    // Private constructor เพื่อป้องกันการสร้าง instance
    private RoleConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    // Role constants ในรูปแบบ lowercase
    public static final String CUSTOMER = "customer";
    public static final String ADMINISTRATOR = "administrator";
    public static final String ADMIN_COMPANY = "admin_company";
    public static final String UM_WORKING_GROUP = "um_working_group"; // คณะทำงาน
    public static final String UM_SUBCOMMITEE = "um_subcommitee"; // คณะอนุกรรมการ
    public static final String UM_PROJECT_MANAGER = "um_project_manager"; // ผู้จัดการโครงการ
    public static final String UM_PROJECT_ASSISTANT = "um_project_assistant"; // ผู้ช่วยผู้จัดการโครงการ
    public static final String UM_LEGAL_TEAM = "um_legal_team"; // ทีมกฎหมาย
    public static final String UM_DIRECTOR_OF_BDI = "um_director_of_bdi"; // ผู้อำนวยการสำนักงาน
    public static final String UM_ADMIN_QRCODE = "um_admin_qrcode";
    public static final String UM_EVENT_MANAGER = "um_event_manager";
}
