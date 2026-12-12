package common.service;

import common.dto.CustomerDTO;
import common.dto.NewCustomerDTO;
import jakarta.jws.WebService;

/**
 * Defines the SOAP interface for customer management.
 * Allows employees to create and retrieve customers.
 */
@WebService
public interface CustomerServiceBean {

    // Creates a new customer and returns the persisted customer data
    CustomerDTO createCustomer(NewCustomerDTO data);
}