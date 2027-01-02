package common.service;

import common.dto.StockDTO;
import jakarta.jws.WebService;
import java.util.List;

@WebService
public interface StockServiceBean {

    List<StockDTO> searchStocks(String companyName);
    List<StockDTO> getStockHistory(String symbols);
}