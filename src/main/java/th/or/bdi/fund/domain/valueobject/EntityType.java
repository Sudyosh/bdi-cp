package th.or.bdi.fund.domain.valueobject;

public enum EntityType {
    INDIVIDUAL("บุคคลธรรมดา"),
    LEGAL_ENTITY("นิติบุคคล");

    private final String description;

    EntityType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

}
