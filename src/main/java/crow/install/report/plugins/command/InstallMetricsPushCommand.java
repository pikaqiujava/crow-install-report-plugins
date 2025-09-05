package crow.install.report.plugins.command;

import lombok.Builder;
import lombok.Data;
import crow.install.report.plugins.query.strategy.SurefireIndicatorStrategyType;

import java.io.File;
import java.util.List;

@Data
@Builder
public class InstallMetricsPushCommand {
    private String jobName;
    private SurefireIndicatorStrategyType type;
    private String pushGatewayUrl;
    private List<File> dirs;
    private String groupId;
    private String artifactId;
    private String version;
}
