package Core.Exceptions;

public class DataMappingException extends RuntimeException {
    public DataMappingException(String message) {
        super(message);
    }

    public DataMappingException(String message, Throwable cause) {
        super(message, cause);
    }
}