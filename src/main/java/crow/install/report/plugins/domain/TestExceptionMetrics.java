package crow.install.report.plugins.domain;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TestExceptionMetrics {
    private String methodName = "";
    private String exceptionType;
    private String message;
    private String stackTrace = "";
}