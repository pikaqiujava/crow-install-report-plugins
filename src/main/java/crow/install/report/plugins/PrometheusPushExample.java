package crow.install.report.plugins;

import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.Gauge;
import io.prometheus.client.exporter.PushGateway;

import java.io.IOException;

@Deprecated
public class PrometheusPushExample {

    public static void main(String[] args) {
        // Pushgateway host
        String pushGatewayUrl = "localhost:9091";

        // Create a metrics registry
        CollectorRegistry registry = new CollectorRegistry();

        // Create some sample metrics
        Gauge buildStatus = Gauge.build()
                .name("build_status")
                .help("Build status: 0=fail, 1=success, 2=warning")
                .labelNames("service")
                .register(registry);

        Gauge testSuccessRate = Gauge.build()
                .name("test_success_rate")
                .help("Test success rate")
                .labelNames("service")
                .register(registry);

        Gauge testFailureRate = Gauge.build()
                .name("test_failure_rate")
                .help("Test failure rate")
                .labelNames("service")
                .register(registry);

        // Set the indicator value
        buildStatus.labels("my-service").set(1); // 1 = success
        testSuccessRate.labels("my-service").set(0.85); // 85% Success rate
        testFailureRate.labels("my-service").set(0.15); // 15% Failure rate

        // Push to Pushgateway
        try {
            PushGateway pg = new PushGateway(pushGatewayUrl);
            pg.pushAdd(registry, "my-service"); // job name is "my-service"
            System.out.println("Success push  to Pushgateway: " + pushGatewayUrl);
        } catch (IOException e) {
            System.err.println("Push failure: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
