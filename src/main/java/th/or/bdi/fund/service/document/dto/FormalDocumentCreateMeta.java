package th.or.bdi.fund.service.document.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FormalDocumentCreateMeta {

    private DocumentElement header;
    private DocumentElement content;
    private DocumentElement signFooter;
    private DocumentElement footer;

    public FormalDocumentCreateMeta setMeta(DocumentElement header, DocumentElement content, DocumentElement signFooter,
            DocumentElement footer) {
        this.header = header;
        this.content = content;
        this.signFooter = signFooter;
        this.footer = footer;
        return this;
    }

}
