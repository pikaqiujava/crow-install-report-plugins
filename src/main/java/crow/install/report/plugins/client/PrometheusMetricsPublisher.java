package crow.install.report.plugins.client;

import crow.install.report.plugins.command.TestMetricsRegistry;
import crow.install.report.plugins.domain.InstallMetricsReport;
import io.prometheus.client.Collector;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.PushGateway;
import lombok.extern.slf4j.Slf4j;
import crow.install.report.plugins.exception.MetricsPublishException;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class PrometheusMetricsPublisher implements MetricsPublisher {
    private final String pushGatewayUrl;
    private final TestMetricsRegistry metricsRegistry;

    public PrometheusMetricsPublisher(String pushGatewayUrl) {
        this.pushGatewayUrl = Objects.requireNonNull(pushGatewayUrl, "PushGateway URL cannot be null");
        this.metricsRegistry = new TestMetricsRegistry();
    }

    @Override
    public void publishMetrics(InstallMetricsReport report, Map<String, String> metadata) throws MetricsPublishException {
        try {
            // Record metrics
            metricsRegistry.recordMetrics(report);

            // Push to PushGateway
            PushGateway pushGateway = new PushGateway(pushGatewayUrl);

            // Create grouping key from metadata
            String artifactId = metadata.get("artifact_id");
            Map<String, String> groupingKey = new HashMap<>();
            groupingKey.put("group", metadata.get("group_id"));
            groupingKey.put("artifact", artifactId);
            groupingKey.put("version", metadata.get("version"));
            groupingKey.put("instance", artifactId);
            log.debug("Metrics to be pushed:\n{}", getFormattedMetrics(metricsRegistry.getRegistry()));
            pushGateway.pushAdd(metricsRegistry.getRegistry(),
                    metadata.get("job"), groupingKey);

            log.info("Successfully pushed metrics to PushGateway");
        } catch (Exception e) {
            log.error("Failed to push metrics to PushGateway", e);
            throw new MetricsPublishException("Failed to push metrics", e);
        }
    }

    private String getFormattedMetrics(CollectorRegistry registry) {
        StringBuilder sb = new StringBuilder();
        Enumeration<Collector.MetricFamilySamples> samples = registry.metricFamilySamples();
        while (samples.hasMoreElements()) {
            Collector.MetricFamilySamples family = samples.nextElement();
            sb.append("# HELP ").append(family.name).append(" ").append(family.help).append("\n");
            sb.append("# TYPE ").append(family.name).append(" ").append(family.type).append("\n");
            for (Collector.MetricFamilySamples.Sample sample : family.samples) {
                sb.append(sample.name);
                if (sample.labelNames.size() > 0) {
                    sb.append("{");
                    for (int i = 0; i < sample.labelNames.size(); i++) {
                        if (i > 0) sb.append(",");
                        sb.append(sample.labelNames.get(i)).append("=\"")
                                .append(sample.labelValues.get(i)).append("\"");
                    }
                    sb.append("}");
                }
                sb.append(" ").append(sample.value).append("\n");
            }
        }
        return sb.toString();
    }
}