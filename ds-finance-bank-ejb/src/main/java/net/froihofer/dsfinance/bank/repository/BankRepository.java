package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.Bank;
import jakarta.annotation.security.PermitAll;


/**
 * Internal EJB repository without remote access.
 * Allows calls from services and BankBootstrap without
 * requiring an authenticated user.
 * User authentication and role-based authorization
 * are enforced at the service layer.
 */
@Stateless
// Internal repository without remote access.
@PermitAll
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class BankRepository {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a bank by its primary key
    public Bank findById(Long bankId) {
        return em.find(Bank.class, bankId);
    }

    // Persists a new bank
    public void save(Bank bank) {
        em.persist(bank);
    }

    // Returns the existing bank or null if not initialized
    public Bank findBank() {
        try {
            return em.createQuery("SELECT b FROM Bank b", Bank.class)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}