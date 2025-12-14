package th.or.bdi.fund.service.user.mapper;

import th.or.bdi.fund.entity.BDIAccCompanyJpa;
import th.or.bdi.fund.service.user.dto.UserDto.AccCompanyResponse;

public class AccCompanyMapper {

    private AccCompanyMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static AccCompanyResponse mapToResponse(BDIAccCompanyJpa jpa) {
        return AccCompanyResponse.builder()
                .companyName(jpa.getCompanyName())
                .companyName(jpa.getCompanyNameTh())
                .taxId(jpa.getTaxId())
                .registerCapital(jpa.getRegisterCapital())
                .country(jpa.getCountry())
                .district(jpa.getDistrict())
                .subdistrict(jpa.getSubdistrict())
                .zip(jpa.getZip())
                .location(jpa.getLocation())
                .registerDate(jpa.getRegisterDate())
                .website(jpa.getWebsite())
                .build();
    }
}
