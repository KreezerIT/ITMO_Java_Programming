package Infrastructure.Services;

import Infrastructure.Interfaces.Logger;

public class ConsoleLoggerImpl implements Logger {
    public void log(String message) {
        System.out.println("[ConsoleLogger] " + message);
    }
}
