package common.service;

import common.dto.DepotStatusDTO;
import jakarta.jws.WebService;

@WebService

public interface DepotServiceBean

{
    public DepotStatusDTO getDepotStatusById(long customerId);
    public DepotStatusDTO getDepotStatus();

}
