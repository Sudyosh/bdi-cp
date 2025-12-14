package th.or.bdi.fund.util;

import java.text.MessageFormat;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public class ResponseHelper {

    public static ResponseEntity<byte[]> ofFile(String contentType, String fileName, byte[] content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, MessageFormat.format("inline; filename=\"{0}\"", fileName))
                .contentType(MediaType.parseMediaType(contentType))
                .body(content);
    }

    public static ResponseEntity<byte[]> ofFile(MediaType contentType, String fileName, byte[] content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, MessageFormat.format("inline; filename=\"{0}\"", fileName))
                .contentType(contentType)
                .body(content);
    }

    public static ResponseEntity<byte[]> ofFileAttachment(MediaType contentType, String fileName, byte[] content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, MessageFormat.format("attachment; filename=\"{0}\"", fileName))
                .contentType(contentType)
                .body(content);
    }

    public static ResponseEntity<byte[]> ofFileAttachment(String contentType, String fileName, byte[] content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, MessageFormat.format("attachment; filename=\"{0}\"", fileName))
                .contentType(MediaType.parseMediaType(contentType))
                .body(content);
    }

}