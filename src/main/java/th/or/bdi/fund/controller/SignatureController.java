package th.or.bdi.fund.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.entity.SignatureJpa.SignatureType;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.signature.SignatureService;
import th.or.bdi.fund.service.signature.dto.SignatureDto.SignatureRequest;
import th.or.bdi.fund.service.signature.dto.SignatureDto.SignatureResponse;
import th.or.bdi.fund.service.signature.dto.SignatureDto.SignatureUpdateRequest;

@RestController
@RequestMapping("/api/v1/signatures")
@Tag(name = "Signatures", description = "จัดการข้อมูลลายเซ็นและตราประทับ")
@RequiredArgsConstructor
public class SignatureController {

    private final SignatureService signatureService;
    private final CurrentUserService currentUserService;

    @PostMapping
    @Operation(summary = "สร้างลายเซ็นหรือตราประทับใหม่", description = "สร้างลายเซ็นหรือตราประทับใหม่สำหรับผู้ใช้ปัจจุบัน")
    public SignatureResponse create(@Valid @RequestBody SignatureRequest request) {
        Long userId = currentUserService.getCurrentUserId();
        return signatureService.create(userId, request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "ดูรายละเอียดลายเซ็นหรือตราประทับ", description = "ดูรายละเอียดลายเซ็นหรือตราประทับตาม ID")
    public SignatureResponse getById(@PathVariable Long id) {
        Long userId = currentUserService.getCurrentUserId();
        return signatureService.getById(id, userId);
    }

    @GetMapping
    @Operation(summary = "ดูรายการลายเซ็นและตราประทับทั้งหมด", description = "ดูรายการลายเซ็นและตราประทับทั้งหมดของผู้ใช้ปัจจุบัน")
    public List<SignatureResponse> getAll(
            @RequestParam(required = false) SignatureType type) {
        Long userId = currentUserService.getCurrentUserId();

        if (type != null) {
            return signatureService.getByType(userId, type);
        }

        return signatureService.getAllByOwner(userId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "อัปเดตลายเซ็นหรือตราประทับ", description = "อัปเดตข้อมูลลายเซ็นหรือตราประทับ")
    public SignatureResponse update(
            @PathVariable Long id,
            @Valid @RequestBody SignatureUpdateRequest request) {
        Long userId = currentUserService.getCurrentUserId();
        return signatureService.update(id, userId, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "ลบลายเซ็นหรือตราประทับ", description = "ลบลายเซ็นหรือตราประทับตาม ID")
    public void delete(@PathVariable Long id) {
        Long userId = currentUserService.getCurrentUserId();
        signatureService.delete(id, userId);
    }
}
