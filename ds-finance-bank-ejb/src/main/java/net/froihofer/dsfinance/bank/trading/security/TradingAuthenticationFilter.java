package net.froihofer.dsfinance.bank.trading.security;

import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Adds HTTP Basic Authentication to Trading Service requests.
 */
public class TradingAuthenticationFilter implements ClientRequestFilter {

    private final String authorizationHeader;

    public TradingAuthenticationFilter(String username, String password) {
        String credentials = username + ":" + password;

        this.authorizationHeader = "Basic " +
                Base64.getEncoder().encodeToString(
                        credentials.getBytes(StandardCharsets.UTF_8)
                );
    }

    @Override
    public void filter(ClientRequestContext requestContext) {
        requestContext.getHeaders().putSingle(
                HttpHeaders.AUTHORIZATION,
                authorizationHeader
        );
    }
}