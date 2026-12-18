package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "Stock")
public class Stock {

    // Stock symbol is used as a natural primary key
    @Id
    private String symbol;

    private String companyName;

    // Stock price with eight decimal places
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal price;

    // Market capitalization
    private long marketCap;

    // Timestamp of the last cache update
    private Instant cacheTime;

    // Default constructor required by JPA
    public Stock() {
    }

    public Stock(String symbol, String companyName,
                 BigDecimal price, long marketCap,
                 Instant cacheTime) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
        this.marketCap = marketCap;
        this.cacheTime = cacheTime;
    }

    // No setter: the primary key must not change after persistence
    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public long getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(long marketCap) {
        this.marketCap = marketCap;
    }

    public Instant getCacheTime() {
        return cacheTime;
    }

    public void setCacheTime(Instant cacheTime) {
        this.cacheTime = cacheTime;
    }
}