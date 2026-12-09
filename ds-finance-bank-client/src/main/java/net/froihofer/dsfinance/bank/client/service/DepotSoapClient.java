package net.froihofer.dsfinance.bank.client.service;

import common.service.DepotServiceBean;
import jakarta.xml.ws.BindingProvider;
import service.DepotServiceBeanImpl;
import common.service.DepotStatusDTO;

public class DepotSoapClient {

    public DepotStatusDTO getDepotStatus(String username, String password) {

        DepotServiceBeanImpl service = new DepotServiceBeanImpl();
        DepotServiceBean port = service.getDepotServiceBeanImplPort();

        BindingProvider bp = (BindingProvider) port;

        bp.getRequestContext().put(
                BindingProvider.USERNAME_PROPERTY, username);

        bp.getRequestContext().put(
                BindingProvider.PASSWORD_PROPERTY, password);

        return port.getDepotStatus();
    }
}