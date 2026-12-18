package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.*;
import jakarta.annotation.security.PermitAll;

import java.util.List;

@Stateless
// Internal repository without remote access.
// Authorization is enforced at the service layer.
@PermitAll
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class CustomerRepository {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a customer by primary key
    public Customer findById(Long customerId) {
        return em.find(Customer.class, customerId);
    }

    // Finds customers by first or last name
    public List<Customer> findByName(String name) {
        return em.createQuery(
                        """
                        SELECT c FROM Customer c
                        WHERE LOWER(c.person.firstName) LIKE LOWER(:name)
                           OR LOWER(c.person.lastName) LIKE LOWER(:name)
                        """, Customer.class)
                .setParameter("name", "%" + name + "%")
                .getResultList();
    }

    // Finds a customer by their unique username
    public Customer findByUsername(String username) {
        return em.createQuery(
                        """
                        SELECT c FROM Customer c
                        WHERE c.person.username = :username
                        """, Customer.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // Persists all entities explicitly within one transaction
    public Customer save(Address address, Person person,
                         Customer customer, Bank bank) {

        em.persist(address);
        em.persist(person);

        PersonRole role = new PersonRole(person, Roles.CUSTOMER);
        em.persist(role);

        em.persist(customer);

        Depot depot = new Depot(customer, bank);
        em.persist(depot);

        return customer;
    }
}