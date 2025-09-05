package crow.install.report.plugins.domain;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@ToString
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TestClassMetricsResult extends AggregateRoot {
    private String className;
    private int testsRun;
    private int failures;
    private int errors;
    private int skipped;
    private double timeElapsed;
    private List<TestExceptionMetrics> exceptions = new ArrayList<>();

    public double getSuccessRate() {
        int success = testsRun - failures - errors - skipped;
        return roundingRate(success / (double) testsRun);
    }
}