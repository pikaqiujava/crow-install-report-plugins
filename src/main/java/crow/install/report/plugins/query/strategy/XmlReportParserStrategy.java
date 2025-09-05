package crow.install.report.plugins.query.strategy;

import crow.install.report.plugins.domain.TestClassMetricsResult;
import crow.install.report.plugins.domain.TestExceptionMetrics;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class XmlReportParserStrategy implements SurefireReportParserStrategy {

    private final SAXReader reader = new SAXReader();

//    public XmlReportParser() throws SAXException {
//        this.reader = new SAXReader();
        // Disable external entity resolution to prevent XXE attacks
//        this.reader.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
//        this.reader.setFeature("http://xml.org/sax/features/external-general-entities", false);
//        this.reader.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
//    }

    /**
     * Parsing test report files in XML format
     *
     * @param file XML Report documents
     * @return TestClassResult Object, failed to parse and return null
     */
    @Override
    public TestClassMetricsResult parse(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            log.warn("XML Report file does not exist or is invalid: {}", file);
            return null;
        }

        try {
            Document document = reader.read(file);
            Element rootElement = document.getRootElement();

            TestClassMetricsResult.TestClassMetricsResultBuilder resultBuilder = TestClassMetricsResult.builder();
            List<TestExceptionMetrics> exceptions = new ArrayList<>();

            // PARSE TESTSUITE ATTRIBUTE
            resultBuilder.className(rootElement.attributeValue("name"));
            resultBuilder.testsRun(Integer.parseInt(rootElement.attributeValue("tests", "0")));
            resultBuilder.failures(Integer.parseInt(rootElement.attributeValue("failures", "0")));
            resultBuilder.errors(Integer.parseInt(rootElement.attributeValue("errors", "0")));
            resultBuilder.skipped(Integer.parseInt(rootElement.attributeValue("skipped", "0")));
            resultBuilder.timeElapsed(Double.parseDouble(rootElement.attributeValue("time", "0.0")));

            // Analyze test cases and exception information
            @SuppressWarnings("unchecked")
            List<Element> testcases = rootElement.elements("testcase");

            for (Element testcase : testcases) {
                String methodName = testcase.attributeValue("name");

                // Check if there is an error element
                Element errorElement = testcase.element("error");
                if (errorElement != null) {
                    TestExceptionMetrics.TestExceptionMetricsBuilder exceptionMetricsBuilder = TestExceptionMetrics.builder();
                    exceptionMetricsBuilder.methodName(methodName);
                    exceptionMetricsBuilder.exceptionType(errorElement.attributeValue("type"));
                    exceptionMetricsBuilder.message(errorElement.attributeValue("message"));
                    exceptionMetricsBuilder.stackTrace(errorElement.getTextTrim());
                    exceptions.add(exceptionMetricsBuilder.build());
                }

                // Check if there is a failure element
                Element failureElement = testcase.element("failure");
                if (failureElement != null) {
                    TestExceptionMetrics.TestExceptionMetricsBuilder exceptionMetricsBuilder = TestExceptionMetrics.builder();
                    exceptionMetricsBuilder.methodName(methodName);
                    exceptionMetricsBuilder.exceptionType(failureElement.attributeValue("type"));
                    exceptionMetricsBuilder.message(failureElement.attributeValue("message"));
                    exceptionMetricsBuilder.stackTrace(failureElement.getTextTrim());
                    exceptions.add(exceptionMetricsBuilder.build());
                }
            }

            resultBuilder.exceptions(exceptions);
            TestClassMetricsResult result = resultBuilder.build();

            if (result.getClassName() == null) {
                log.warn("The XML file format is incorrect and the test class name is missing: {}", file.getName());
                return null;
            }

            log.debug("Successfully parsed XML report: {}, number of tests: {}, number of exceptions: {}",
                    file.getName(), result.getTestsRun(), exceptions.size());
            return result;

        } catch (DocumentException e) {
            log.error("Parsing XML report file failed: {}", file.getName(), e);
            return null;
        } catch (NumberFormatException e) {
            log.error("XML Report a number format error in the file: {}", file.getName(), e);
            return null;
        } catch (Exception e) {
            log.error("An unknown error occurred while parsing an XML report file: {}", file.getName(), e);
            return null;
        }
    }

    /**
     * Batch parsing XML report files
     *
     * @param files XML report file list
     * @return Analytical results list
     */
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

//    public static void main(String[] args) throws SAXException {
//        XmlReportParserStrategy parser = new XmlReportParserStrategy();
//        File reportsDir = new File("crow-install-report-plugins/src/test/java/crow/install/report/surefire-reports");
//        File[] files = reportsDir.toPath().toFile().listFiles((dir, name) -> name.endsWith(".xml"));
//        List<TestClassMetricsResult> results = parser.parseReports(Arrays.stream(files).toList());
//        System.out.println(new Gson().toJson(results));
//    }
}
