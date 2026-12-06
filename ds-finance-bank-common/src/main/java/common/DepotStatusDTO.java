package common;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

import java.io.Serializable;
import java.util.List;
@XmlAccessorType(XmlAccessType.FIELD)
public class DepotStatusDTO implements Serializable

{
    private long customerId;
    private List<StockPositionDTO> positions;
    private double totalInvested;
    private double totalCurrent;

    public DepotStatusDTO() {}

    public DepotStatusDTO(long customerId, List<StockPositionDTO> positions, double totalInvested, double totalCurrent)
    {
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

    public double getTotalInvested() {
        return totalInvested;
    }

    public double getTotalCurrent() {
        return totalCurrent;
    }
}
