package th.or.bdi.fund.domain.valueobject;

public enum ApplicationGroupStatus {
    REGISTERED("ลงทะเบียน"),
    FUNDED_AND_DOCUMENT_VERIFY("ได้รับทุน/ยืนยันเอกสาร"),
    CONTRACT("ทำสัญญา"),
    DISBURSEMENT("เบิกเงิน");

    private final String description;

    ApplicationGroupStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
