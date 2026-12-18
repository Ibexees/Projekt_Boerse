package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.Stock;

@Stateless
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class StockRepository {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a stock by its symbol
    public Stock findBySymbol(String symbol) {
        return em.find(Stock.class, symbol);
    }

    // Persists a new stock
    public void save(Stock stock) {
        em.persist(stock);
    }
}