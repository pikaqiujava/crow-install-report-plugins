package crow.install.report.plugins.query;

import crow.install.report.plugins.domain.TestClassMetricsResult;
import crow.install.report.plugins.query.strategy.InstallMetricsStrategyContext;
import crow.install.report.plugins.query.strategy.SurefireIndicatorStrategyType;
import crow.install.report.plugins.query.strategy.SurefireReportParserStrategy;

import java.io.File;
import java.util.List;

public class InstallMetricsQueryService {

    public TestClassMetricsResult reports(File dir, SurefireIndicatorStrategyType type){
        SurefireReportParserStrategy strategy = InstallMetricsStrategyContext.apply(type);
        return strategy.parse(dir);
    }

    public List<TestClassMetricsResult> reports(List<File> dirs, SurefireIndicatorStrategyType type){
        SurefireReportParserStrategy strategy = InstallMetricsStrategyContext.apply(type);
        return strategy.parseReports(dirs);
    }
}
