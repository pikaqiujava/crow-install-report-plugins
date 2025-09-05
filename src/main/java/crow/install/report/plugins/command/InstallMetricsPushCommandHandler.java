package crow.install.report.plugins.command;

import lombok.extern.slf4j.Slf4j;
import crow.install.report.plugins.client.MetricsPublisher;
import crow.install.report.plugins.client.PrometheusMetricsPublisher;
import crow.install.report.plugins.domain.InstallMetricsReport;
import crow.install.report.plugins.domain.TestClassMetricsResult;
import crow.install.report.plugins.exception.CommandHandlingException;
import crow.install.report.plugins.query.InstallMetricsQueryService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class InstallMetricsPushCommandHandler {
    private final InstallMetricsQueryService queryService;
    private final MetricsPublisher metricsPublisher;

    public InstallMetricsPushCommandHandler(String pushGatewayUrl) {
        this.queryService = new InstallMetricsQueryService();
        this.metricsPublisher = new PrometheusMetricsPublisher(pushGatewayUrl);
    }

    public void handle(InstallMetricsPushCommand command) throws CommandHandlingException {
        try {
            // Query test results
            List<TestClassMetricsResult> results =
                    queryService.reports(command.getDirs(), command.getType());

            // Create report
            InstallMetricsReport.InstallMetricsReportBuilder reportBuilder = InstallMetricsReport.builder();
            reportBuilder.classResults(results);
            reportBuilder.projectName(command.getJobName());
            InstallMetricsReport report = reportBuilder.build();
            report.calculateGlobalMetrics();

            // Prepare metadata
            Map<String, String> metadata = new HashMap<>();
            metadata.put("job", command.getJobName());
            metadata.put("group_id", command.getGroupId());
            metadata.put("artifact_id", command.getArtifactId());
            metadata.put("version", command.getVersion());

            // Publish metrics
            metricsPublisher.publishMetrics(report, metadata);
        } catch (Exception e) {
            log.error("Failed to handle metrics push command", e);
            throw new CommandHandlingException("Failed to handle metrics push", e);
        }
    }
}
