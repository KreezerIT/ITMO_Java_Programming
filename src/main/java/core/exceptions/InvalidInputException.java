package core.exceptions;

public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String input, String reason) {
        super("The input '" + input + "' is invalid: " + reason);
    }
}