package net.froihofer.dsfinance.bank.repository;

import jakarta.ejb.*;
import jakarta.persistence.*;
import net.froihofer.dsfinance.bank.entity.Depot;

@Stateless
@TransactionAttribute(TransactionAttributeType.MANDATORY)
public class DepotRepository {

    @PersistenceContext(unitName = "ds-finance-bank-persunit")
    private EntityManager em;

    // Finds a depot by its primary key
    public Depot findById(Long depotId) {
        return em.find(Depot.class, depotId);
    }

    // Finds the unique depot associated with a customer
    public Depot findByCustomerId(Long customerId) {
        return em.createQuery(
                        """
                        SELECT d FROM Depot d
                        WHERE d.customer.customerId = :customerId
                        """, Depot.class)
                .setParameter("customerId", customerId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}