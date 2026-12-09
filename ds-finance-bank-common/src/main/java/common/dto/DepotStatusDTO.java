package common.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
public class DepotStatusDTO implements Serializable {

    private long customerId;
    private List<StockPositionDTO> positions;
    private BigDecimal totalInvested;
    private BigDecimal totalCurrent;

    public DepotStatusDTO() {}

    public DepotStatusDTO(long customerId,
                          List<StockPositionDTO> positions,
                          BigDecimal totalInvested,
                          BigDecimal totalCurrent) {

        this.customerId = customerId;
        this.positions = positions;
        this.totalInvested = totalInvested;
        this.totalCurrent = totalCurrent;
    }

    public long getCustomerId() {
        return customerId;
    }

    public List<StockPositionDTO> getPositions() {
        return positions;
    }

    public BigDecimal getTotalInvested() {
        return totalInvested;
    }

    public BigDecimal getTotalCurrent() {
        return totalCurrent;
    }
}