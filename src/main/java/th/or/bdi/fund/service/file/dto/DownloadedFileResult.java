package th.or.bdi.fund.service.file.dto;

import org.springframework.core.io.InputStreamResource;

public class DownloadedFileResult {
    private final InputStreamResource resource;
    private final String contentType;

    public DownloadedFileResult(InputStreamResource resource, String contentType) {
        this.resource = resource;
        this.contentType = contentType;
    }

    public InputStreamResource getResource() {
        return resource;
    }

    public String getContentType() {
        return contentType;
    }
}