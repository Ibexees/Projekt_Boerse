package common.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

import java.io.Serializable;
import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
public class StockDTO implements Serializable {

    private String companyName;
    private BigDecimal price;
    private String symbol;
    private long marketCapitalization;

    public StockDTO() {}

    public StockDTO(String symbol, String companyName,
                    BigDecimal price, long marketCapitalization) {
        this.companyName = companyName;
        this.price = price;
        this.symbol = symbol;
        this.marketCapitalization = marketCapitalization;
    }

    public String getCompanyName() {
        return companyName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getSymbol() {
        return symbol;
    }

    public long getMarketCapitalization() {
        return marketCapitalization;
    }
}