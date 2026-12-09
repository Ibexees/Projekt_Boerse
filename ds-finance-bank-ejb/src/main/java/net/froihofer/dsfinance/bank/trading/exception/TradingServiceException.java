package net.froihofer.dsfinance.bank.trading.exception;

import jakarta.ejb.ApplicationException;

/**
 * Base exception for all Trading Service errors.
 */
@ApplicationException(rollback = false)
public abstract class TradingServiceException extends RuntimeException {

    protected TradingServiceException(String message) {
        super(message);
    }

    protected TradingServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}