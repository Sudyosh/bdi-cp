package th.or.bdi.fund.exception.base;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaseExceptionResponse {
    private Integer errorCode;
    private String message;
    private List<String> errors;

}
