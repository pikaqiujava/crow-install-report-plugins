package crow.install.report.plugins.metricsmojo;

import org.junit.Test;
import crow.install.report.plugins.command.InstallMetricsPushCommand;
import crow.install.report.plugins.command.InstallMetricsPushCommandHandler;
import crow.install.report.plugins.query.strategy.SurefireIndicatorStrategyType;

import java.io.File;
import java.util.Arrays;


public class TestMetricsMojoTest {

    @Test
    public void test_execute() throws Exception {
        InstallMetricsPushCommandHandler commandHandler = new InstallMetricsPushCommandHandler("localhost:9091");
        commandHandler.handle(InstallMetricsPushCommand.builder()
                        .jobName("install_metrics_report")
                        .type(SurefireIndicatorStrategyType.TXT)
                        .dirs(Arrays.stream(new File("src/test/java/crow/install/report/surefire-reports").listFiles()).toList())
                        .artifactId("crow-install-report-plugins")
                        .groupId("com.crow")
                        .version("3.2.2")
                .build());
    }
}
