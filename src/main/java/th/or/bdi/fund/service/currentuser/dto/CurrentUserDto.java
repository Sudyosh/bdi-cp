package th.or.bdi.fund.service.currentuser.dto;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@AllArgsConstructor
public class CurrentUserDto {
    Long id;
    String username;
    Set<String> roles;
}
