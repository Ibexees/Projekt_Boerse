package net.froihofer.dsfinance.bank.trading;

import net.froihofer.dsfinance.bank.trading.config.TradingConfig;
import net.froihofer.dsfinance.bank.trading.dto.TradingStockDTO;
import net.froihofer.dsfinance.bank.trading.mapper.TradingResponseMapper;
import net.froihofer.dsfinance.bank.trading.exception.TradingServiceException;
import net.froihofer.dsfinance.bank.trading.exception.TradingHttpException;
import net.froihofer.dsfinance.bank.trading.exception.TradingConnectionException;
import net.froihofer.dsfinance.bank.trading.exception.TradingTimeoutException;
import net.froihofer.dsfinance.bank.trading.exception.TradingMappingException;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.Singleton;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLException;

import net.froihofer.dsfinance.bank.trading.security.TradingAuthenticationFilter;

// >>>>> JUST FOR TESTING!!!!!!! <<<<<<
import jakarta.annotation.security.PermitAll;

/**
 * Manages REST communication with the external Trading Service.
 */
@Singleton
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class StockExchangeManager {

    private Client client;
    private WebTarget baseTarget;

    // Loads the configuration and initializes the REST client.
    @PostConstruct
    public void init() {
        initializeClient(TradingConfig.load());
    }

    // Initializes the REST client using the provided configuration.
    void initializeClient(TradingConfig config) {

        client = ClientBuilder.newBuilder()
                .connectTimeout(config.getConnectTimeout(), TimeUnit.SECONDS)
                .readTimeout(config.getReadTimeout(), TimeUnit.SECONDS)
                .register(new TradingAuthenticationFilter(
                        config.getUsername(),
                        config.getPassword()
                ))
                .build();

        baseTarget = client.target(config.getBaseUrl())
                .path("trading")
                .path("stock");
    }
    // Releases REST client resources.
    @PreDestroy
    public void destroy() {
        if (client != null) {
            client.close();
        }
    }

    // ==================== REST OPERATIONS ====================

    // TODO: Remove @PermitAll after testing and configure proper access permissions.
    @PermitAll
    // Searches for stocks by company name.
    public List<TradingStockDTO> search(String partOfCompanyName) {
        return executeGet(baseTarget
                .path("search")
                .queryParam("partOfCompanyName", partOfCompanyName));
    }

    // Retrieves current quotes for one or more stock symbols.
    public List<TradingStockDTO> quote(List<String> symbols) {
        return executeGet(baseTarget
                .path(String.join(",", symbols))
                .path("quote"));
    }

    // Retrieves historical prices for a stock.
    public List<TradingStockDTO> history(String symbol) {
        return executeGet(baseTarget
                .path(symbol)
                .path("history"));
    }

    // Buys the specified number of shares.
    public BigDecimal buy(String symbol, int quantity) {
        return executeTrade(symbol, quantity, "buy");
    }

    // Sells the specified number of shares.
    public BigDecimal sell(String symbol, int quantity) {
        return executeTrade(symbol, quantity, "sell");
    }

    // ==================== HTTP REQUESTS ====================

    // Executes a GET request and maps the response to stock DTOs.
    private List<TradingStockDTO> executeGet(WebTarget target) {
        try (Response response = target
                .request(MediaType.APPLICATION_JSON)
                .get()) {

            validateResponse(response);

            return TradingResponseMapper.readStocks(response);

        } catch (ProcessingException | TradingMappingException e) {
            throw classifyFailure(e);
        }
    }

    // Executes a buy or sell request and returns the price per share.
    private BigDecimal executeTrade(
            String symbol, int quantity, String operation) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        try (Response response = baseTarget
                .path(symbol)
                .path(operation)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(quantity))) {

            validateResponse(response);

            return TradingResponseMapper.readPrice(response);

        } catch (ProcessingException | TradingMappingException e) {
            throw classifyFailure(e);
        }
    }

    // ==================== ERROR HANDLING ====================

    // Validates the HTTP response status.
    private void validateResponse(Response response) {
        int status = response.getStatus();

        if (status != 200) {
            throw new TradingHttpException(
                    status,
                    "Trading Service HTTP error: " + status
            );
        }
    }

    // Classifies REST communication failures by their root causes.
    private TradingServiceException classifyFailure(RuntimeException e) {

        // Check for timeout errors.
        for (Throwable cause = e;
             cause != null;
             cause = cause.getCause()) {

            if (cause instanceof SocketTimeoutException
                    || cause instanceof HttpTimeoutException
                    || cause.getClass().getName().equals(
                    "org.apache.http.conn.ConnectTimeoutException")) {

                return new TradingTimeoutException(
                        "Trading Service request timed out", e
                );
            }
        }

        // Check for connection errors.
        for (Throwable cause = e;
             cause != null;
             cause = cause.getCause()) {

            if (cause instanceof SocketException
                    || cause instanceof UnknownHostException
                    || cause instanceof SSLException) {

                return new TradingConnectionException(
                        "Cannot connect to Trading Service", e
                );
            }
        }

        // Preserve mapping errors.
        if (e instanceof TradingMappingException mappingException) {
            return mappingException;
        }

        // Handle other REST communication failures.
        return new TradingConnectionException(
                "Trading Service request failed", e
        );
    }
}