package th.or.bdi.fund.domain.valueobject;

import lombok.Getter;

@Getter
public final class Language {

    public Language(String en, String th) {
        this.en = en;
        this.th = th;
    }

    private final String en;
    private final String th;
}
