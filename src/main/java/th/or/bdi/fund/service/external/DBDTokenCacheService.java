package th.or.bdi.fund.service.external;

import java.time.LocalDateTime;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Service สำหรับจัดการ token caching
 * เก็บ token ใน memory และ refresh อัตโนมัติเมื่อ token หมดอายุ
 */
@Slf4j
@Service
public class DBDTokenCacheService {

    @Value("${external.dbd.api.auth.token-cache-ttl:3600}")
    private int tokenCacheTtl; // TTL in seconds

    @Getter
    private String cachedToken;
    private LocalDateTime tokenExpiryTime;
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * ตรวจสอบว่า token ยังใช้ได้หรือไม่
     * 
     * @return true ถ้า token ยังใช้ได้, false ถ้า token หมดอายุหรือไม่มี
     */
    public boolean isTokenValid() {
        lock.lock();
        try {
            if (cachedToken == null || tokenExpiryTime == null) {
                return false;
            }
            return LocalDateTime.now().isBefore(tokenExpiryTime);
        } finally {
            lock.unlock();
        }
    }

    /**
     * ดึง token ที่ cached ไว้
     * 
     * @return token ถ้ายังใช้ได้, null ถ้าไม่มีหรือหมดอายุ
     */
    public String getToken() {
        lock.lock();
        try {
            if (isTokenValid()) {
                log.debug("Returning cached token");
                return cachedToken;
            }
            log.debug("Token expired or not available");
            return null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * เก็บ token ใหม่พร้อมกับตั้งค่า expiry time
     * 
     * @param token token ที่ต้องการเก็บ
     */
    public void setToken(String token) {
        lock.lock();
        try {
            this.cachedToken = token;
            this.tokenExpiryTime = LocalDateTime.now().plusSeconds(tokenCacheTtl);
            log.info("Token cached successfully. Expires at: {}", tokenExpiryTime);
        } finally {
            lock.unlock();
        }
    }

    /**
     * ลบ token ที่ cached ไว้ (ใช้เมื่อต้องการ force refresh)
     */
    public void clearToken() {
        lock.lock();
        try {
            this.cachedToken = null;
            this.tokenExpiryTime = null;
            log.info("Token cache cleared");
        } finally {
            lock.unlock();
        }
    }
}
