package th.or.bdi.fund.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.external.DBDApiService;
import th.or.bdi.fund.service.external.DBDTokenCacheService;
import th.or.bdi.fund.service.external.dto.DBDApiDtos.ProfileRequest;
import th.or.bdi.fund.service.external.dto.DBDApiDtos.ValidateTokenResponse;

/**
 * Controller สำหรับ external API endpoints
 */
@RestController
@RequestMapping("/api/v1/external/dbd")
@Tag(name = "DBD API", description = "เรียก DBD API และจัดการ token caching")
@RequiredArgsConstructor
public class DBDApiController {

    private final DBDApiService externalApiService;
    private final DBDTokenCacheService tokenCacheService;

    @GetMapping("/auth/validate")
    @Operation(summary = "ขอ token จาก external API", description = "เรียก endpoint /ws/auth/validate เพื่อขอ token และเก็บไว้ใน cache")
    @RequireRole({ RoleConstants.CUSTOMER })
    public ResponseEntity<ValidateTokenResponse> validateToken() {
        String token = externalApiService.getToken();
        ValidateTokenResponse response = ValidateTokenResponse.builder()
                .result(token)
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/profile")
    @Operation(summary = "ดึงข้อมูล profile จาก external API", description = "เรียก endpoint /general/profile โดยใช้ token ที่ cached ไว้อัตโนมัติ")
    @RequireRole({ RoleConstants.CUSTOMER })
    public ResponseEntity<Object> getProfile(ProfileRequest request) {
        Object profile = externalApiService.getProfile(request.getOrganizationJuristicID());
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/auth/clear-cache")
    @Operation(summary = "ลบ token cache", description = "ลบ token ที่ cached ไว้เพื่อบังคับให้ขอ token ใหม่ในครั้งถัดไป")
    @RequireRole({ RoleConstants.CUSTOMER })
    public ResponseEntity<String> clearTokenCache() {
        tokenCacheService.clearToken();
        return ResponseEntity.ok("Token cache cleared successfully");
    }
}
