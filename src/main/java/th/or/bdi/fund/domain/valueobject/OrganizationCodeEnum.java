package th.or.bdi.fund.domain.valueobject;

public enum OrganizationCodeEnum {
    RIN("RIN"),
    MAN("ฝ่ายพัฒนากำลังคน"),
    IPP("ฝ่ายส่งเสริมอุตสาหกรรมและประสานเครือข่าย");

    private String description;

    OrganizationCodeEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }
}
