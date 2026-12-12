package net.froihofer.dsfinance.bank.repository;

import common.enums.TradeStatus;
import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.*;

import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class TradeTransactionRepository {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a transaction by its primary key
    public TradeTransaction findById(Long tradeId) {
        return em.find(TradeTransaction.class, tradeId);
    }

    // Finds an existing transaction by its unique request ID
    public TradeTransaction findByRequestId(String requestId) {
        return em.createQuery(
                        """
                        SELECT t FROM TradeTransaction t
                        WHERE t.requestId = :requestId
                        """, TradeTransaction.class)
                .setParameter("requestId", requestId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    // Persists a new trade transaction
    public void save(TradeTransaction transaction) {
        em.persist(transaction);
    }

    // Checks whether any unresolved transactions exist
    public boolean existsUnresolvedTransactions() {
        return em.createQuery(
                        """
                        SELECT COUNT(t) FROM TradeTransaction t
                        WHERE t.status IN :statuses
                        """, Long.class)
                .setParameter("statuses", List.of(
                        TradeStatus.PENDING,
                        TradeStatus.EXECUTED,
                        TradeStatus.UNKNOWN))
                .getSingleResult() > 0;
    }
}