package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.Bank;

@Stateless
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
}