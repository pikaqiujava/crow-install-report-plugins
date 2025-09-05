package crow.install.report.plugins.exception;

public class CommandHandlingException extends Exception{
    public CommandHandlingException(String message, Exception e) {
        super(message, e);
    }
}
