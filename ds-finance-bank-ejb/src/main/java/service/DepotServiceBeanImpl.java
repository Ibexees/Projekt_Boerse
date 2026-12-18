package service;

import common.service.DepotServiceBean;
import common.dto.DepotStatusDTO;
import common.dto.StockPositionDTO;

import jakarta.annotation.security.PermitAll;
import jakarta.ejb.Stateless;
import jakarta.jws.WebService;

import java.util.ArrayList;
import java.math.BigDecimal;

@Stateless(name = "DepotServiceBeanImpl")
@WebService(
        endpointInterface = "common.service.DepotServiceBean",
        serviceName = "DepotServiceBeanImpl"
)
@PermitAll
public class DepotServiceBeanImpl implements DepotServiceBean {

    @Override
    public DepotStatusDTO getDepotStatus() {
        return new DepotStatusDTO(
                1,
                new ArrayList<StockPositionDTO>(),
                BigDecimal.ONE,
                BigDecimal.ONE
        );
    }

    @Override
    public DepotStatusDTO getDepotStatusById(long customerId) {
        return null;
    }
}