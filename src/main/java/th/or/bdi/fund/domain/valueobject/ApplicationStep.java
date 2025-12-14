package th.or.bdi.fund.domain.valueobject;

public enum ApplicationStep {
    DYNAMIC_FIELDS("ขั้นตอนที่ 1: ข้อมูลโครงการ"),
    BUSINESS_TYPE("ขั้นตอนที่ 2: ประเภทธุรกิจ"),
    DESCRIPTION("ขั้นตอนที่ 3: คำอธิบายโครงการ"),
    DOCUMENTS("ขั้นตอนที่ 4: เอกสารนำเสนอโครงการ");

    private final String description;

    ApplicationStep(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

}
