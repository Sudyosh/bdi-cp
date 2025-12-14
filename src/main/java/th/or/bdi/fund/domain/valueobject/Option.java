package th.or.bdi.fund.domain.valueobject;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Option<T> {

    public Option(String label, T value) {
        this.label = label;
        this.value = value;
    }

    public Option(String label, T value, int order) {
        this.label = label;
        this.value = value;
        this.order = order;
    }

    public Option(String label, T value, String description) {
        this.label = label;
        this.value = value;
        this.description = description;
    }

    public Option(String label, T value, String description, int order) {
        this.label = label;
        this.value = value;
        this.description = description;
        this.order = order;
    }

    private String label;
    private T value;
    private int order = 0;
    private String description = "";

}
