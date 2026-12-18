package net.froihofer.dsfinance.bank.client.service;

import common.service.CustomerDTO;
import common.service.NewCustomerDTO;
import common.service.CustomerServiceBean;
import jakarta.xml.ws.BindingProvider;
import service.CustomerServiceBeanImpl;

import java.util.List;

/**
 * Connects the Swing client to the Customer SOAP Service.
 * Sends authenticated requests to create new bank customers.
 */
public class CustomerSoapClient {

    CustomerServiceBeanImpl service;
    CustomerServiceBean port;
    BindingProvider bp;

    public CustomerDTO createCustomer(NewCustomerDTO data,
                                      String username,
                                      String password) {

        /*// Create the SOAP service and obtain its port
        CustomerServiceBeanImpl service = new CustomerServiceBeanImpl();
        CustomerServiceBean port = service.getCustomerServiceBeanImplPort();

        // Configure authentication credentials
        BindingProvider bp = (BindingProvider) port;

        bp.getRequestContext().put(
                BindingProvider.USERNAME_PROPERTY, username);

        bp.getRequestContext().put(
                BindingProvider.PASSWORD_PROPERTY, password);*/

        setSoapContext(username,password);

        // Send the customer creation request
        return port.createCustomer(data);
    }

    public CustomerDTO findCustomerById(long customerId, String username, String password)
    {
       setSoapContext(username,password);
       return port.findCustomerByID(customerId);
    }

    public List<CustomerDTO> findCustomerName(String name, String username, String password)
    {
        setSoapContext(username,password);
        return port.findCustomerByName(name);
    }

    private void setSoapContext(String username, String password)
    {
        // Create the SOAP service and obtain its port
        service = new CustomerServiceBeanImpl();
        port = service.getCustomerServiceBeanImplPort();

        // Configure authentication credentials
        bp = (BindingProvider) port;

        bp.getRequestContext().put(
                BindingProvider.USERNAME_PROPERTY, username);

        bp.getRequestContext().put(
                BindingProvider.PASSWORD_PROPERTY, password);
    }
}