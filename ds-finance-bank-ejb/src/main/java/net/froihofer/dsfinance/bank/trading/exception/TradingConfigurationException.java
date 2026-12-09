package net.froihofer.dsfinance.bank.trading.exception;

/**
 * Represents missing or invalid trading configuration.
 */
public class TradingConfigurationException extends TradingServiceException {

    public TradingConfigurationException(String message) {
        super(message);
    }

    public TradingConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}