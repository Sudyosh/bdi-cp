package th.or.bdi.fund.service.admin;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.repository.UserRepository;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;
import th.or.bdi.fund.service.admin.mapper.UserMapper;

@Service
@RequiredArgsConstructor
public class AdminUseCaseImpl {
    private final UserRepository userRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }
}
