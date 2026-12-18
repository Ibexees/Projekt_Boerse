package net.froihofer.dsfinance.bank.trading.exception;

/**
 * Represents HTTP errors returned by the Trading Service.
 */
public class TradingHttpException extends TradingServiceException {

    private final int statusCode;

    public TradingHttpException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}