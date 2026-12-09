package net.froihofer.dsfinance.bank.trading.config;

import net.froihofer.dsfinance.bank.trading.exception.TradingConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Properties;

/**
 * Loads and validates trading configuration from
 * trading.properties and environment variables.
 */
public class TradingConfig {

    private final String baseUrl;
    private final int connectTimeout;
    private final int readTimeout;
    private final String username;
    private final String password;

    public TradingConfig(
            String baseUrl,
            int connectTimeout,
            int readTimeout,
            String username,
            String password) {

        // Validate base URL.
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new TradingConfigurationException(
                    "Base URL is missing"
            );
        }

        try {
            URI uri = URI.create(baseUrl);

            if (uri.getHost() == null ||
                    !("http".equalsIgnoreCase(uri.getScheme()) ||
                            "https".equalsIgnoreCase(uri.getScheme()))) {

                throw new TradingConfigurationException(
                        "Invalid base URL"
                );
            }

        } catch (IllegalArgumentException e) {
            throw new TradingConfigurationException(
                    "Invalid base URL", e
            );
        }

        // Validate timeout values.
        if (connectTimeout <= 0 || readTimeout <= 0) {
            throw new TradingConfigurationException(
                    "Timeout values must be greater than zero"
            );
        }

        // Validate authentication credentials.
        if (username == null || username.isBlank()) {
            throw new TradingConfigurationException(
                    "TRADING_USERNAME is missing"
            );
        }

        if (password == null || password.isBlank()) {
            throw new TradingConfigurationException(
                    "TRADING_PASSWORD is missing"
            );
        }

        this.baseUrl = baseUrl;
        this.connectTimeout = connectTimeout;
        this.readTimeout = readTimeout;
        this.username = username;
        this.password = password;
    }

    // Loads properties and environment variables.
    public static TradingConfig load() {

        Properties properties = new Properties();

        try (InputStream input = TradingConfig.class
                .getResourceAsStream("/trading.properties")) {

            if (input == null) {
                throw new TradingConfigurationException(
                        "trading.properties not found"
                );
            }

            properties.load(input);

            return new TradingConfig(
                    properties.getProperty("trading.base-url"),
                    Integer.parseInt(properties.getProperty("trading.connect-timeout")),
                    Integer.parseInt(properties.getProperty("trading.read-timeout")),
                    System.getenv("TRADING_USERNAME"),
                    System.getenv("TRADING_PASSWORD")
            );

        } catch (IOException | IllegalArgumentException e) {
            throw new TradingConfigurationException(
                    "Cannot load trading configuration", e
            );
        }
    }

    // ==================== GETTERS ====================

    public String getBaseUrl() {
        return baseUrl;
    }

    public int getConnectTimeout() {
        return connectTimeout;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}