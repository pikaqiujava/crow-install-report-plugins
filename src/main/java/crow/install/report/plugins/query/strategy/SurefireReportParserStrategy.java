package crow.install.report.plugins.query.strategy;

import crow.install.report.plugins.domain.TestClassMetricsResult;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public interface SurefireReportParserStrategy {

    List<TestClassMetricsResult> results = new ArrayList<>();

    TestClassMetricsResult parse(File file);
    List<TestClassMetricsResult> parseReports(List<File> file);
}
