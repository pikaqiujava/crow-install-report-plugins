package crow.install.report.plugins.command;

import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.Gauge;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import crow.install.report.plugins.domain.InstallMetricsReport;
import crow.install.report.plugins.domain.TestClassMetricsResult;
import crow.install.report.plugins.domain.TestExceptionMetrics;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class TestMetricsRegistry {
    @Getter
    private final CollectorRegistry registry;
    private final Map<String, Gauge> gauges;

    public TestMetricsRegistry() {
        this.registry = new CollectorRegistry();
        this.gauges = new HashMap<>();
        initializeMetrics();
    }

    private void initializeMetrics() {
        // Global metrics
        registerGauge("test_total", "Total number of tests");
        registerGauge("test_failures", "Number of test failures");
        registerGauge("test_errors", "Number of test errors");
        registerGauge("test_skipped", "Number of skipped tests");
        registerGauge("test_time_elapsed", "Total test execution time");
        registerGauge("test_success_rate", "Test success rate");
        registerGauge("test_failure_rate", "Test failure rate");
        registerGauge("test_error_rate", "Test error rate");
        registerGauge("test_skipped_rate", "Test skipped rate");
        registerGauge("test_status", "Overall test status");
        registerGauge("test_traffic_light", "Traffic light status");

        // Class level metrics
        registerGauge("test_class_total", "Number of tests in class", "test_class");
        registerGauge("test_class_failures", "Number of failures in class", "test_class");
        registerGauge("test_class_errors", "Number of errors in class", "test_class");
        registerGauge("test_class_skipped", "Number of skipped tests in class", "test_class");
        registerGauge("test_class_time_elapsed", "Class execution time", "test_class");
        registerGauge("test_class_success_rate", "Class success rate", "test_class");

        // Exception metrics
        registerGauge("test_exception_count", "Test exception count", "test_class", "method", "exception_type");
        registerGauge("test_exception_message", "Test exception message hash", "test_class", "method", "exception_type");
    }

    private void registerGauge(String name, String help, String... labelNames) {
        Gauge gauge = Gauge.build()
                .name(name)
                .help(help)
                .labelNames(labelNames)
                .register(registry);
        gauges.put(name, gauge);
    }

    public void recordMetrics(InstallMetricsReport report) {
        // Record global metrics
        setGaugeValue("test_total", report.getTotalTests());
        setGaugeValue("test_failures", report.getTotalFailures());
        setGaugeValue("test_errors", report.getTotalErrors());
        setGaugeValue("test_skipped", report.getTotalSkipped());
        setGaugeValue("test_time_elapsed", report.getTotalTime());
        setGaugeValue("test_success_rate", report.getSuccessRate());
        setGaugeValue("test_failure_rate", report.getFailureRate());
        setGaugeValue("test_error_rate", report.getErrorRate());
        setGaugeValue("test_skipped_rate", report.getSkippedRate());
        setGaugeValue("test_status", report.isSuccess() ? 0 : 1);
        setGaugeValue("test_traffic_light", report.getTrafficLightValue());

        // Record class level metrics
        for (TestClassMetricsResult classResult : report.getClassResults()) {
            String className = classResult.getClassName();
            setGaugeValue("test_class_total", classResult.getTestsRun(), className);
            setGaugeValue("test_class_failures", classResult.getFailures(), className);
            setGaugeValue("test_class_errors", classResult.getErrors(), className);
            setGaugeValue("test_class_skipped", classResult.getSkipped(), className);
            setGaugeValue("test_class_time_elapsed", classResult.getTimeElapsed(), className);
            setGaugeValue("test_class_success_rate", classResult.getSuccessRate(), className);

            // Record exception metrics
            for (TestExceptionMetrics exception : classResult.getExceptions()) {
                String[] labels = {
                        className,
                        exception.getMethodName(),
                        exception.getExceptionType()
                };
                setGaugeValue("test_exception_count", 1, labels);
                setGaugeValue("test_exception_message",
                        exception.getMessage().hashCode(), labels);
            }
        }
    }

    private void setGaugeValue(String name, double value, String... labelValues) {
        Gauge gauge = gauges.get(name);
        if (gauge != null) {
            if (labelValues.length > 0) {
                gauge.labels(labelValues).set(value);
            } else {
                gauge.set(value);
            }
        }
    }
}
