package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import net.froihofer.dsfinance.bank.entity.Person;
import jakarta.annotation.security.PermitAll;

// Stateless EJB for database access
@Stateless

// Internal repository without remote access.
// Authorization is enforced at the service layer.
@PermitAll
// Requires an existing transaction from the service
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class PersonRepository {

    // Injects the container-managed EntityManager
    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a person by their unique username
    public Person findByUsername(String username) {
        return em.createQuery(
                        "SELECT p FROM Person p WHERE p.username = :username",
                        Person.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // Checks whether the username already exists
    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }
}