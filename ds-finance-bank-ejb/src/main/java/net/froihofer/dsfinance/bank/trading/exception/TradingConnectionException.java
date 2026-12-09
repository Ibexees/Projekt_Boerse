package net.froihofer.dsfinance.bank.trading.exception;

/**
 * Represents connection failures during REST communication.
 */
public class TradingConnectionException extends TradingServiceException {

    public TradingConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}