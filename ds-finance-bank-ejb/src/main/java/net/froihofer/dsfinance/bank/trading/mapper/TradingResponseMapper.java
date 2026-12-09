package net.froihofer.dsfinance.bank.trading.mapper;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;

import net.froihofer.dsfinance.bank.trading.dto.TradingStockDTO;
import net.froihofer.dsfinance.bank.trading.exception.TradingMappingException;

import java.math.BigDecimal;
import java.util.List;

/**
 * Converts Trading Service responses into Java objects.
 */
public final class TradingResponseMapper {

    private TradingResponseMapper() {
    }

    public static List<TradingStockDTO> readStocks(Response response) {
        try {
            return response.readEntity(
                    new GenericType<List<TradingStockDTO>>() {}
            );

        } catch (ProcessingException e) {
            throw new TradingMappingException(
                    "Cannot map stock data", e
            );
        }
    }

    public static BigDecimal readPrice(Response response) {
        try {
            return new BigDecimal(
                    response.readEntity(String.class).trim()
            );

        } catch (ProcessingException | NumberFormatException e) {
            throw new TradingMappingException(
                    "Cannot map stock price", e
            );
        }
    }
}