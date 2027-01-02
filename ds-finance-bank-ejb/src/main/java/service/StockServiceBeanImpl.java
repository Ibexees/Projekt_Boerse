package service;

import common.dto.StockDTO;
import common.service.StockServiceBean;

import jakarta.annotation.security.PermitAll;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.jws.WebService;

import net.froihofer.dsfinance.bank.trading.StockExchangeManager;

import java.util.List;
import java.util.regex.Pattern;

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
    public List<StockDTO> searchStocks(String searchQuery) {

        if(isSymbolList(searchQuery))
        {
            return stockExchangeManager.quote(searchQuery);
        }
        else
        {
            return stockExchangeManager.search(searchQuery);
        }
    }

    @Override
    public List<StockDTO> getStockHistory(String symbols){

        return stockExchangeManager.history(symbols);
    }

    // One or more groups of exactly 4 letters, separated by commas, e.g. "AAPL" or "aapl,MSFT,Goog"
    private static final Pattern SYMBOL_LIST = Pattern.compile("[A-Za-z]{1,5}(,[A-Za-z]{1,5})*");

    public static boolean isSymbolList(String input) {
        return input != null && SYMBOL_LIST.matcher(input).matches();
    }
}