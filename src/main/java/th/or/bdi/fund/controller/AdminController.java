package th.or.bdi.fund.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.service.admin.AdminUseCaseImpl;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "จัดการข้อมูลผู้ดูแลระบบ")
@RequiredArgsConstructor
public class AdminController {
    private final AdminUseCaseImpl useCase;

    @GetMapping("")
    @Operation(summary = "ดูรายชื่อผู้ใช้งานทั้งหมด")
    public List<UserResponse> getAllUsers() {
        return useCase.getAllUsers();
    }
}
