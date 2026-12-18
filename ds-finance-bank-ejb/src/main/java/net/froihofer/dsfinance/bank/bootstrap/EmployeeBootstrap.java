package net.froihofer.dsfinance.bank.bootstrap;

import common.enums.CountryCode;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.*;
import net.froihofer.dsfinance.bank.repository.PersonRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

/**
 * Initializes the default bank employee at application startup.
 * Reads credentials from environment variables and stores
 * the password as a BCrypt hash.
 * Creates the associated Address, Person, Employee and PersonRole
 * within a single transaction.
 * Preserves existing accounts during application restarts.
 */
@Singleton
@Startup
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class EmployeeBootstrap {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    @EJB
    private PersonRepository personRepository;

    @PostConstruct
    public void init() {

        // Read credentials from environment variables
        String username = System.getenv("BANK_EMPLOYEE_USERNAME");
        String password = System.getenv("BANK_EMPLOYEE_PASSWORD");

        // Skip initialization if credentials are missing
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return;
        }

        // Preserve existing accounts
        if (personRepository.existsByUsername(username)) {
            return;
        }

        // Validate BCrypt password length
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password is too long");
        }

        // Hash the password before storing it
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));

        // Create the employee address
        Address address = new Address(CountryCode.AT, "Wien", null, null);
        em.persist(address);

        // Create the employee identity
        Person person = new Person(
                username, address, passwordHash,
                "Bank", "Administrator"
        );
        em.persist(person);
        em.flush();

        // Create the employee and assign the employee role
        em.persist(new Employee(person, "Administration"));
        em.persist(new PersonRole(person, Roles.EMPLOYEE));
    }
}