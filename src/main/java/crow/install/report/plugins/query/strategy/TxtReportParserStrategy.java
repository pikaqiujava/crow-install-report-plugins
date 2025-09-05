package crow.install.report.plugins.query.strategy;

import crow.install.report.plugins.domain.TestClassMetricsResult;
import crow.install.report.plugins.domain.TestExceptionMetrics;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class TxtReportParserStrategy implements SurefireReportParserStrategy {

    private static final Pattern SUMMARY_PATTERN = Pattern.compile(
            "Tests run: (\\d+), Failures: (\\d+), Errors: (\\d+), Skipped: (\\d+), Time elapsed: ([\\d\\.]+) s"
    );

    private static final Pattern TEST_SET_PATTERN = Pattern.compile(
            "Test set: (.+)"
    );

    private static final Pattern EXCEPTION_PATTERN = Pattern.compile(
            "([\\w\\.]+Exception): (.+)"
    );

    @Override
    public TestClassMetricsResult parse(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            log.warn("TXT Report file does not exist or is invalid: {}", file);
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            TestClassMetricsResult.TestClassMetricsResultBuilder resultBuilder = TestClassMetricsResult.builder();
            List<TestExceptionMetrics> exceptions = new ArrayList<>();

            String line;
            while ((line = reader.readLine()) != null) {
                Matcher testSetMatcher = TEST_SET_PATTERN.matcher(line);
                if (testSetMatcher.find()) {
                    resultBuilder.className(testSetMatcher.group(1));
                    continue;
                }

                Matcher summaryMatcher = SUMMARY_PATTERN.matcher(line);
                if (summaryMatcher.find()) {
                    resultBuilder.testsRun(Integer.parseInt(summaryMatcher.group(1)));
                    resultBuilder.failures(Integer.parseInt(summaryMatcher.group(2)));
                    resultBuilder.errors(Integer.parseInt(summaryMatcher.group(3)));
                    resultBuilder.skipped(Integer.parseInt(summaryMatcher.group(4)));
                    resultBuilder.timeElapsed(Double.parseDouble(summaryMatcher.group(5)));
                    continue;
                }

                Matcher exceptionMatcher = EXCEPTION_PATTERN.matcher(line);
                if (exceptionMatcher.find()) {
                    TestExceptionMetrics.TestExceptionMetricsBuilder exceptionMetricsBuilder = TestExceptionMetrics.builder();
                    exceptionMetricsBuilder.exceptionType(exceptionMatcher.group(1));
                    exceptionMetricsBuilder.message(exceptionMatcher.group(2));
                    exceptionMetricsBuilder.methodName("");
                    exceptionMetricsBuilder.stackTrace("");
                    exceptions.add(exceptionMetricsBuilder.build());
                }
            }

            resultBuilder.exceptions(exceptions);
            TestClassMetricsResult result = resultBuilder.build();

            // Verify the parsing results
            if (result.getClassName() == null || result.getTestsRun() == 0) {
                log.warn("The TXT file format is incorrect and the necessary information is missing.: {}", file.getName());
                return null;
            }

            log.debug("Successfully parsed TXT report: {}, number of tests: {}", file.getName(), result.getTestsRun());
            return result;

        } catch (IOException e) {
            log.error("Analyze TXT report file failed: {}", file.getName(), e);
            return null;
        } catch (NumberFormatException e) {
            log.error("TXT reports a numeric format error in the file: {}", file.getName(), e);
            return null;
        }
    }

    @Override
    public List<TestClassMetricsResult> parseReports(List<File> files) {
        for (File file : files) {
            TestClassMetricsResult result = parse(file);
            if (result != null) {
                results.add(result);
            }
        }
        return results;
    }

//    public static void main(String[] args) {
//        TxtReportParser parser = new TxtReportParser();
//        File reportsDir = new File("crow-install-report-plugins/src/test/java/crow/install/report/surefire-reports");
//        File[] files = reportsDir.toPath().toFile().listFiles((dir, name) -> name.endsWith(".txt"));
//        List<TestClassMetricsResult> results = parser.parseReports(Arrays.stream(files).toList());
//        System.out.println(new Gson().toJson(results));
//    }
}
