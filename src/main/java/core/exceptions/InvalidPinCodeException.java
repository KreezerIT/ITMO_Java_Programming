package core.exceptions;

public class InvalidPinCodeException extends RuntimeException {
    public InvalidPinCodeException() {
        super("The provided PIN code is invalid.");
    }
}