package common.service;

import common.dto.CustomerDTO;
import common.dto.NewCustomerDTO;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Defines the SOAP interface for customer management.
 * Allows employees to create and retrieve customers.
 */
@WebService
public interface CustomerServiceBean {

    // Creates a new customer and returns the persisted customer data
    CustomerDTO createCustomer(NewCustomerDTO data);
    CustomerDTO findCustomerByID(long customerId);
    List<CustomerDTO> findCustomerByName(String name);
    CustomerDTO findCustomerByUserName(String username);
}