package core.exceptions;

public class WrongCurrencyException extends RuntimeException {
    public WrongCurrencyException(String currencyOne, String currencyTwo) {
        super("The currency '" + currencyOne + "' is not equals '" + currencyTwo + "'");
    }
}
