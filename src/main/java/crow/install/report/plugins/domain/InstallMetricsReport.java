package crow.install.report.plugins.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InstallMetricsReport extends AggregateRoot {
    private String projectName;
    private List<TestClassMetricsResult> classResults = new ArrayList<>();
    private int totalTests;
    private int totalFailures;
    private int totalErrors;
    private int totalSkipped;
    private double totalTime;
    private double successRate;
    private double failureRate;
    private double errorRate;
    private double skippedRate;
    private int trafficLightValue; // 0=GREEN, 1=YELLOW, 2=RED

    public void calculateGlobalMetrics() {
        totalTests = classResults.stream().mapToInt(TestClassMetricsResult::getTestsRun).sum();
        totalFailures = classResults.stream().mapToInt(TestClassMetricsResult::getFailures).sum();
        totalErrors = classResults.stream().mapToInt(TestClassMetricsResult::getErrors).sum();
        totalSkipped = classResults.stream().mapToInt(TestClassMetricsResult::getSkipped).sum();
        totalTime = rounding(classResults.stream().mapToDouble(TestClassMetricsResult::getTimeElapsed).sum());

        successRate = roundingRate((totalTests - totalFailures - totalErrors) / (double) totalTests);
        failureRate = roundingRate(totalFailures / (double) totalTests);
        errorRate = roundingRate(totalErrors / (double) totalTests);
        skippedRate = roundingRate(totalSkipped / (double) totalTests);

        // Traffic light logic
        if (failureRate >= 0.2 || errorRate >= 0.2) {
            trafficLightValue = 2; // RED
        } else if (failureRate > 0 || errorRate > 0) {
            trafficLightValue = 1; // YELLOW
        } else {
            trafficLightValue = 0; // GREEN
        }
    }

    public boolean isSuccess() {
        return totalFailures == 0 && totalErrors == 0;
    }
}

