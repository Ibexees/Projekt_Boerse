package net.froihofer.dsfinance.bank.trading.exception;

/**
 * Represents errors during Trading Service response mapping.
 */
public class TradingMappingException extends TradingServiceException {

    public TradingMappingException(String message, Throwable cause) {
        super(message, cause);
    }
}