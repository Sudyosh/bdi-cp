package th.or.bdi.fund.service.user;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.Option;
import th.or.bdi.fund.entity.BDIAccCompanyJpa;
import th.or.bdi.fund.entity.BDIAccJuristicTypeJpa;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.BDIAccCompanyMemberRepository;
import th.or.bdi.fund.repository.BDIAccJuristicTypeRepository;
import th.or.bdi.fund.repository.UserRepository;
import th.or.bdi.fund.service.user.dto.UserDto.AccCompanyResponse;
import th.or.bdi.fund.service.user.mapper.AccCompanyMapper;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BDIAccJuristicTypeRepository BDIAccJuristicTypeRepository;
    private final BDIAccCompanyMemberRepository BDIAccCompanyMemberRepository;

    public AccCompanyResponse getCompany(Long userId) {
        BDIAccCompanyJpa company = userRepository.findCompanyByUserId(userId)
                .orElseThrow(() -> new BaseNotFoundException("error.company.user.notfound", userId));

        var result = AccCompanyMapper.mapToResponse(company);

        if (company.getType() != null) {
            Optional<BDIAccJuristicTypeJpa> type = BDIAccJuristicTypeRepository.findById(company.getType());
            if (type.isPresent()) {
                result.setType(type.get().getType());
            }
        }

        return result;
    }

    public List<Option<Long>> listCompanies(Long userId) {
        var companies = BDIAccCompanyMemberRepository.findByUserIdCompanyActive(userId);

        return companies.stream()
                .map(d -> new Option<>(d.getCompany().getCompanyNameTh(), d.getCompany().getId()))
                .collect(Collectors.toList());

    }
}
