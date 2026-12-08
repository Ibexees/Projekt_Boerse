package service;
import common.DepotServiceBean;
import common.DepotStatusDTO;
import common.StockPositionDTO;
import jakarta.annotation.security.PermitAll;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import jakarta.jws.WebService;

import java.util.ArrayList;
import java.util.List;


@Stateless(name="DepotServiceBeanImpl")
@WebService(endpointInterface = "common.DepotServiceBean",
        serviceName = "DepotServiceBeanImpl")
//Unfortunately, @Remote also required here as Wildfly does not take it correctly from the interface.
@PermitAll
public class DepotServiceBeanImpl implements DepotServiceBean
{
    @Override
    public DepotStatusDTO getDepotStatus() {
        return new DepotStatusDTO(1, new ArrayList<StockPositionDTO>(), 1,1);
    }

    @Override
    public DepotStatusDTO getDepotStatusById(long customerId) {
        return null;
    }
}
