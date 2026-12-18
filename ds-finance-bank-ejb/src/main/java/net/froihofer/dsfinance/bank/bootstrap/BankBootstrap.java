package net.froihofer.dsfinance.bank.bootstrap;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.*;
import net.froihofer.dsfinance.bank.entity.Bank;
import net.froihofer.dsfinance.bank.repository.BankRepository;

import java.math.BigDecimal;

/**
 * Initializes the bank when the application starts.
 * Creates a bank with an initial investment volume of 1 billion USD
 * if no bank exists in the database.
 * Preserves the existing bank and its balance during restarts.
 */
@Singleton
@Startup
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class BankBootstrap {

    @EJB
    private BankRepository bankRepository;

    @PostConstruct
    public void init() {

        // Create the bank only if it does not exist
        if (bankRepository.findBank() == null) {
            Bank bank = new Bank(
                    new BigDecimal("1000000000.00"),
                    "Finance Bank"
            );

            bankRepository.save(bank);
        }
    }
}