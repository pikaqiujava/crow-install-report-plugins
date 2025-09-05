package crow.install.report.plugins.txtparsing;

import crow.install.report.plugins.command.InstallMetricsPushCommand;
import crow.install.report.plugins.command.InstallMetricsPushCommandHandler;
import crow.install.report.plugins.query.strategy.SurefireIndicatorStrategyType;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.util.Arrays;

@Mojo(name = "publish-test-metrics", defaultPhase = LifecyclePhase.VERIFY)
public class TestMetricsMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    @Parameter(property = "prometheus.pushgateway.url", required = true)
    private String prometheusPushGatewayUrl;

    @Parameter(property = "parser.type", required = true, defaultValue = "TXT")
    private SurefireIndicatorStrategyType type;

    @Parameter(property = "test.results.dir",
            defaultValue = "${project.build.directory}/surefire-reports")
    private String testResultsDir;

    private static final String JOB_NAME = "install_metrics_report";

    @Override
    public void execute() throws MojoExecutionException {
        File file = new File(testResultsDir);
        File[] files = file.toPath().toFile().listFiles();
        if (files == null || files.length == 0) {
            getLog().warn("No test reports found in: " + file.getAbsolutePath());
            throw new MojoExecutionException("No test reports found");
        }
        getLog().info("Collecting test metrics from: " + file.getAbsolutePath());
        try {
            InstallMetricsPushCommandHandler handler = new InstallMetricsPushCommandHandler(prometheusPushGatewayUrl);
            handler.handle(InstallMetricsPushCommand.builder()
                            .jobName(JOB_NAME)
                            .type(type)
                            .dirs(Arrays.stream(files).toList())
                            .groupId(project.getGroupId())
                            .artifactId(project.getArtifactId())
                            .version(project.getVersion())
                    .build());
            getLog().info("Test metrics published to Prometheus PushGateway Successfully !!!");
        } catch (Exception e) {
            throw new MojoExecutionException("Failed to publish test metrics", e);
        }
    }
}