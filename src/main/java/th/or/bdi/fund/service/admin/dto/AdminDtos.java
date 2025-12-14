package th.or.bdi.fund.service.admin.dto;

import lombok.Builder;
import lombok.Value;

public class AdminDtos {

    @Value
    @Builder
    public static class UserResponse {
        Long id;
        String displayName;
    }

}
