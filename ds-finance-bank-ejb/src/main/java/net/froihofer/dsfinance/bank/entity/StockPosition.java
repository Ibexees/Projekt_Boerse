package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "StockPosition")
public class StockPosition {

    // Composite primary key containing depotId and symbol
    @EmbeddedId
    private StockPositionId id;

    // Maps depotId from the composite key to Depot
    @MapsId("depotId")
    @ManyToOne(optional = false)
    @JoinColumn(name = "depotId", nullable = false)
    private Depot depot;

    // Maps symbol from the composite key to Stock
    @MapsId("symbol")
    @ManyToOne(optional = false)
    @JoinColumn(name = "symbol", nullable = false)
    private Stock stock;

    // Number of shares held in the depot
    @Column(nullable = false)
    private int quantity;

    // Total invested amount with two decimal places
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal investedValue;

    // Detects conflicting concurrent updates
    @Version
    private Long version;

    // Default constructor required by JPA
    public StockPosition() {
    }

    public StockPosition(Depot depot, Stock stock,
                         int quantity, BigDecimal investedValue) {
        this.id = new StockPositionId(
                depot.getDepotId(), stock.getSymbol());
        this.depot = depot;
        this.stock = stock;
        this.quantity = quantity;
        this.investedValue = investedValue;
    }

    public StockPositionId getId() {
        return id;
    }

    public Depot getDepot() {
        return depot;
    }

    public Stock getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getInvestedValue() {
        return investedValue;
    }

    public void setInvestedValue(BigDecimal investedValue) {
        this.investedValue = investedValue;
    }

    // Version is managed automatically by JPA
    public Long getVersion() {
        return version;
    }
}