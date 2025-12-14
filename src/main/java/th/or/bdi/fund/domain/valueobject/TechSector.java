package th.or.bdi.fund.domain.valueobject;

public enum TechSector {
    VEHICLE("ยานยนต์ทันสมัย"),
    ELECTRONICS("อิเล็กทรอนิกส์อัจฉริยะ"),
    TOURISM("การท่องเที่ยวกลุ่มรายได้ดี และการท่องเที่ยวเชิกงสุขภาพ"),
    AGRICULTURE("เกษตรและเทคโนโลยีชีวภาพ"),
    FOOD("การแปลรูปอาหาร"),
    ROBOT("หุ่นยนต์"),
    FLIGHT("การบินและโลจิสติกส์"),
    BIOLOGY("เชื่อเพลิงชีวภาพและเคมีชีวภาพ"),
    DIGITAL("ดิจิทัล"),
    MEDICINE("การแพทย์ครบวงจร");

    private final String description;

    TechSector(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
