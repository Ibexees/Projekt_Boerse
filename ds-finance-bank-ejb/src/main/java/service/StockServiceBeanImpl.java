package service;

import common.dto.StockDTO;
import common.service.StockServiceBean;

import jakarta.annotation.security.PermitAll;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.jws.WebService;

import net.froihofer.dsfinance.bank.trading.StockExchangeManager;

import java.util.List;

@Stateless(name = "StockServiceBeanImpl")
@WebService(
        endpointInterface = "common.service.StockServiceBean",
        serviceName = "StockServiceBeanImpl"
)
// TODO: Replace @PermitAll with role-based access control after testing.
@PermitAll
public class StockServiceBeanImpl implements StockServiceBean {

    @EJB
    private StockExchangeManager stockExchangeManager;

    @Override
    public List<StockDTO> searchStocks(String companyName) {

        return stockExchangeManager.search(companyName)
                .stream()
                .map(stock -> new StockDTO(
                        stock.getSymbol(),
                        stock.getCompanyName(),
                        stock.getLastTradePrice(),
                        stock.getMarketCapitalization()
                ))
                .toList();
    }
}