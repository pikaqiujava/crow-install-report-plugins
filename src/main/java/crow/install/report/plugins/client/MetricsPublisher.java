package crow.install.report.plugins.client;

import crow.install.report.plugins.domain.InstallMetricsReport;
import crow.install.report.plugins.exception.MetricsPublishException;

import java.util.Map;

public interface MetricsPublisher {

    void publishMetrics(InstallMetricsReport report, Map<String, String> metadata) throws MetricsPublishException;
}
