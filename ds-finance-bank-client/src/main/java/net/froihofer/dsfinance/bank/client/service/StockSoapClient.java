package net.froihofer.dsfinance.bank.client.service;

import common.service.StockDTO;
import common.service.StockServiceBean;
import jakarta.xml.ws.BindingProvider;
import service.StockServiceBeanImpl;

import java.util.List;

public class StockSoapClient {

    public List<StockDTO> searchStocks(String companyName,
                                       String username,
                                       String password) {

        StockServiceBeanImpl service = new StockServiceBeanImpl();
        StockServiceBean port = service.getStockServiceBeanImplPort();

        BindingProvider bp = (BindingProvider) port;

        bp.getRequestContext().put(
                BindingProvider.USERNAME_PROPERTY, username);

        bp.getRequestContext().put(
                BindingProvider.PASSWORD_PROPERTY, password);

        return port.searchStocks(companyName);
    }
}