package common;

import java.io.Serializable;

public class StockDTO implements Serializable
{
    private String companyName;
    private double price;
    private String symbol;
    private long marketCapitalization;

    public StockDTO(String symbol, String companyName, double price, long marketCapitalization)
    {
        this.companyName = companyName;
        this.price = price;
        this.symbol = symbol;
        this.marketCapitalization = marketCapitalization;

    }

    public String getCompanyName() {
        return companyName;
    }

    public double getPrice() {
        return price;
    }

    public String getSymbol() {
        return symbol;
    }

    public long getMarketCapitalization() {
        return marketCapitalization;
    }
}
