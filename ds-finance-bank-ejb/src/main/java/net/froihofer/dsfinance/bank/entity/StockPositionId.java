package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

// Composite primary key for StockPosition
@Embeddable
public class StockPositionId implements Serializable {

    // References the Depot primary key
    @Column(nullable = false)
    private Long depotId;

    // References the Stock primary key
    @Column(nullable = false)
    private String symbol;

    // Default constructor required by JPA
    public StockPositionId() {
    }

    public StockPositionId(Long depotId, String symbol) {
        this.depotId = depotId;
        this.symbol = symbol;
    }

    public Long getDepotId() {
        return depotId;
    }

    public String getSymbol() {
        return symbol;
    }

    // Compares both components of the primary key
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof StockPositionId other)) return false;

        return Objects.equals(depotId, other.depotId)
                && Objects.equals(symbol, other.symbol);
    }

    // Generates a hash code from both key components
    @Override
    public int hashCode() {
        return Objects.hash(depotId, symbol);
    }
}