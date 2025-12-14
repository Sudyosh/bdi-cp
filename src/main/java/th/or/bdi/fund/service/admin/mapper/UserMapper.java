package th.or.bdi.fund.service.admin.mapper;

import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;

public class UserMapper {
    private UserMapper() {
    }

    public static UserResponse toResponse(BDIUserJpa user) {

        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .displayName(user.getDisplayName())
                .build();
    }
}
