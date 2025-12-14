package th.or.bdi.fund.service.grantapplication.mapper;

import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.GrantWithdrawalJpa;
import th.or.bdi.fund.service.admin.mapper.UserMapper;
import th.or.bdi.fund.service.grantapplication.dto.WithdrawalDto.WithdrawalResponse;

public final class WithdrawalMapper {
    private WithdrawalMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static WithdrawalResponse mapToResponse(GrantWithdrawalJpa withdrawal) {

        Language status = new Language(withdrawal.getStatus().name(),
                withdrawal.getStatus().getDescription());
        return WithdrawalResponse.builder()
                .id(withdrawal.getId())
                .grantApplicationId(withdrawal.getGrantApplication().getId())
                .reason(withdrawal.getReason())
                .status(status)
                .approvedBy(
                        withdrawal.getApprovedBy() != null ? UserMapper.toResponse(withdrawal.getApprovedBy()) : null)
                .approvedAt(withdrawal.getApprovedAt())
                .createdAt(withdrawal.getCreatedAt())
                .updatedAt(withdrawal.getUpdatedAt())
                .build();
    }
}
