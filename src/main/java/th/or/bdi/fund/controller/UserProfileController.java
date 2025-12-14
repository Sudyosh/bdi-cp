package th.or.bdi.fund.controller;

import java.util.Set;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.currentuser.dto.CurrentUserDto;
import th.or.bdi.fund.service.user.UserService;
import th.or.bdi.fund.service.user.dto.UserDto.AccCompanyResponse;

@RestController
@RequestMapping("/api/v1/user")
@Tag(name = "User Profile", description = "จัดการข้อมูลผู้ใช้")
@RequiredArgsConstructor
public class UserProfileController {

    private final CurrentUserService currentUserService;
    private final UserService userService;

    @GetMapping("/{userId}/company")
    @Operation(summary = "ดูข้อมูลบริษัท", description = "ดูข้อมูลบริษัท")
    public AccCompanyResponse getMethodName(@PathVariable Long userId) {
        return userService.getCompany(userId);
    }

    @GetMapping("/profile")
    @Operation(summary = "ดูข้อมูล profile ของตัวเอง", description = "ต้องมี authentication")
    public CurrentUserDto getMyProfile() {
        Long userId = currentUserService.getCurrentUserId();
        String username = currentUserService.getCurrentUsername();
        Set<String> roles = currentUserService.getCurrentUserRoles();

        return CurrentUserDto.builder()
                .id(userId)
                .username(username)
                .roles(roles)
                .build();
    }

    @GetMapping("/roles")
    @Operation(summary = "ดู roles ของตัวเอง")
    public Set<String> getMyRoles() {
        return currentUserService.getCurrentUserRoles();
    }

}
