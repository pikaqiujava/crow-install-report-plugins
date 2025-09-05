package crow.install.report.plugins.exception;

public class MetricsPublishException extends Exception{
    public MetricsPublishException(String message, Exception e) {
        super(message, e);
    }
}
