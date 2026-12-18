package net.froihofer.dsfinance.bank.trading.exception;

/**
 * Represents connection or response timeout errors.
 */
public class TradingTimeoutException extends TradingServiceException {

    public TradingTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}