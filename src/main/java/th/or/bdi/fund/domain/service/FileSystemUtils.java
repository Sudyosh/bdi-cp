package th.or.bdi.fund.domain.service;

import java.util.UUID;
import java.util.Set;

public class FileSystemUtils {
    /**
     * สร้าง object name สำหรับ Minio/S3 โดยรองรับ path/prefix, userId, และ original
     * filename
     * 
     * @param prefix           เช่น "user-profile", "document/contract"
     * @param userId           user id หรือ null
     * @param originalFilename ชื่อไฟล์ต้นฉบับ
     * @return object name เช่น user-profile/123/uuid.png
     */
    public static String buildStorageObjectName(String prefix, String userId, String originalFilename) {
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        String uuid = UUID.randomUUID().toString();
        StringBuilder sb = new StringBuilder();
        if (prefix != null && !prefix.isEmpty()) {
            sb.append(prefix);
            if (!prefix.endsWith("/"))
                sb.append("/");
        }
        if (userId != null && !userId.isEmpty()) {
            sb.append(userId).append("/");
        }
        sb.append(uuid).append(ext);
        return sb.toString();
    }

    /**
     * สร้างข้อความ error แบบสั้น (ชื่อ exception + message) และตัดความยาวไม่เกิน
     * maxLen
     */
    public static String getShortErrorMessage(Throwable e, int maxLen) {
        if (e == null)
            return null;
        String msg = e.getClass().getSimpleName() + ": " + (e.getMessage() != null ? e.getMessage() : "");
        if (msg.length() > maxLen) {
            msg = msg.substring(0, maxLen);
        }
        return msg;
    }

    /**
     * ตรวจสอบ moduleName ว่าอยู่ใน whitelist
     */
    public static void validateModuleName(String moduleName) {
        Set<String> allowedModules = Set.of("user-profile", "document", "grant-application");
        if (moduleName == null || !allowedModules.contains(moduleName)) {
            throw new IllegalArgumentException("Invalid module name");
        }
    }

    /**
     * ตรวจสอบ userId ว่าตรง pattern ที่กำหนด (ตัวอย่าง: ตัวเลขหรือ UUID)
     */
    public static void validateUserId(String userId) {
        if (userId != null && !userId.isEmpty()) {
            // ตัวอย่าง: อนุญาตเฉพาะตัวเลขหรือ UUID
            if (!userId.matches("^[a-zA-Z0-9\\-]+$")) {
                throw new IllegalArgumentException("Invalid userId");
            }
        }
    }

    /**
     * sanitize ชื่อไฟล์ ไม่ให้มี path หรืออักขระอันตราย
     */
    public static String sanitizeFilename(String filename) {
        if (filename == null)
            return null;
        // ตัด path ออก เหลือแค่ชื่อไฟล์
        String name = filename.replaceAll("^.*[\\/]", "");
        // ลบอักขระอันตราย เช่น .. หรือ /
        name = name.replaceAll("[\\\\/]+", "_");
        name = name.replaceAll("\\.\\.", "_");
        return name;
    }
}