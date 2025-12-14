package th.or.bdi.fund.service.user.dto;

import lombok.Builder;
import lombok.Data;

public class UserDto {

    @Data
    @Builder
    public static class AccCompanyResponse {
        private Long id;
        private String taxId; // เลขทะเบียนองกรค์
        private String type; // ประเภทองกรค์
        private String companyNameTh; // ชื่อบริษัท
        private String companyName; // ชื่อบริษัท
        private Integer companyStatus;
        private String registerDate;
        private String typeofService;
        private String subtypeofService;
        private String additionalInfo;
        private String location;
        private String city;
        private String district;
        private String subdistrict;
        private String zip;
        private String country;
        private Integer status;
        private String website;
        private String officeNumber;
        private String phoneNumber;
        private String faxNumber;
        private Boolean isTech;
        private String typeofServiceNonTech;
        private String typeofServiceNonTechOtherName;
        private String subtypeofServiceNonTech;
        private Double registerCapital; // ทุนจดทะเบียน
        private String oldTaxId;
        private String objective;
        private String financeYearLatestRecord;
    }
}
