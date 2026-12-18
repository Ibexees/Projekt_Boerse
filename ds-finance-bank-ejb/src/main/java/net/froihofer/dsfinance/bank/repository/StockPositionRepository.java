package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.*;

import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class StockPositionRepository {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a stock position by its composite primary key
    public StockPosition findById(Long depotId, String symbol) {
        StockPositionId id = new StockPositionId(depotId, symbol);
        return em.find(StockPosition.class, id);
    }

    // Returns all stock positions belonging to a depot
    public List<StockPosition> findByDepotId(Long depotId) {
        return em.createQuery(
                        """
                        SELECT sp FROM StockPosition sp
                        WHERE sp.depot.depotId = :depotId
                        """, StockPosition.class)
                .setParameter("depotId", depotId)
                .getResultList();
    }

    // Persists a new stock position
    public void save(StockPosition position) {
        em.persist(position);
    }

    // Removes a managed stock position after selling all shares
    public void delete(StockPosition position) {
        em.remove(position);
    }
}