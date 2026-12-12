package net.froihofer.dsfinance.bank.entity;

public enum TradeStatus {

    // Transaction created, execution not yet confirmed
    PENDING,

    // External trading service confirmed execution
    EXECUTED,

    // Local database updates successfully completed
    COMPLETED,

    // Transaction definitively failed
    FAILED,

    // External execution result is uncertain
    UNKNOWN
}