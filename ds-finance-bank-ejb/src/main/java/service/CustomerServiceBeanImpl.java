package service;

import common.dto.CustomerDTO;
import common.dto.NewCustomerDTO;
import common.service.CustomerServiceBean;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.*;
import jakarta.jws.WebService;

import net.froihofer.dsfinance.bank.entity.*;
import net.froihofer.dsfinance.bank.repository.*;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates new customers and their associated entities.
 * Only employees are allowed to perform this operation.
 * All database changes are executed in a single transaction.
 */
@Stateless(name = "CustomerServiceBeanImpl")
@WebService(
        endpointInterface = "common.service.CustomerServiceBean",
        serviceName = "CustomerServiceBeanImpl"
)
@RolesAllowed(Roles.EMPLOYEE)
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class CustomerServiceBeanImpl implements CustomerServiceBean {

    @EJB
    private PersonRepository personRepository;

    @EJB
    private CustomerRepository customerRepository;

    @EJB
    private BankRepository bankRepository;

    @Override
    public CustomerDTO createCustomer(NewCustomerDTO data) {

        // Validate the request
        validate(data);

        // Check whether the username already exists
        if (personRepository.existsByUsername(data.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Load the existing bank
        Bank bank = bankRepository.findBank();

        if (bank == null) {
            throw new IllegalStateException("Bank not initialized");
        }

        // Hash the password using BCrypt and a random salt
        String passwordHash = BCrypt.hashpw(
                data.getPassword(),
                BCrypt.gensalt(12)
        );

        // Create the address
        Address address = new Address(
                data.getCountryCode(),
                data.getCity(),
                data.getStreet(),
                data.getNumber()
        );

        // Create the person
        Person person = new Person(
                data.getUsername(),
                address,
                passwordHash,
                data.getFirstName(),
                data.getLastName()
        );

        // Create and persist the customer
        Customer customer = new Customer(person);

        Customer savedCustomer = customerRepository.save(
                address, person, customer, bank
        );

        // Return customer data without the password
        return toDTO(savedCustomer);
    }

    @Override
    public CustomerDTO findCustomerByID(long customerId) {
        Customer customer = customerRepository.findById(customerId);
        return(toDTO(customer));
    }

    @Override
    public List<CustomerDTO> findCustomerByName(String name) {
        List<Customer> customerlist = customerRepository.findByName(name);
        List<CustomerDTO> customerDTOList = new ArrayList<>();
        for(Customer customer : customerlist)
        {
            customerDTOList.add(toDTO(customer));
        }

        return(customerDTOList);
    }

    @Override
    public CustomerDTO findCustomerByUserName(String username) {
        Customer customer = customerRepository.findByUsername(username);
        return(toDTO(customer));
    }


    // Validates mandatory customer data
    private void validate(NewCustomerDTO data) {
        if (data == null
                || isBlank(data.getFirstName())
                || isBlank(data.getLastName())
                || isBlank(data.getUsername())
                || isBlank(data.getPassword())
                || data.getCountryCode() == null) {

            throw new IllegalArgumentException(
                    "Required customer data is missing"
            );
        }

        // BCrypt supports passwords up to 72 bytes
        if (data.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password is too long");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    // Converts the persisted entity into a response DTO
    private CustomerDTO toDTO(Customer customer) {

        Person person = customer.getPerson();
        Address address = person.getAddress();

        CustomerDTO dto = new CustomerDTO();

        dto.setCustomerId(customer.getCustomerId());
        dto.setFirstName(person.getFirstName());
        dto.setLastName(person.getLastName());
        dto.setUsername(person.getUsername());
        dto.setCountryCode(address.getCountryCode());
        dto.setCity(address.getCity());
        dto.setStreet(address.getStreet());
        dto.setNumber(address.getNumber());

        return dto;
    }
}