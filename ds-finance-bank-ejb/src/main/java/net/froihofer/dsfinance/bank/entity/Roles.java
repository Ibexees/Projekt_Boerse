package net.froihofer.dsfinance.bank.entity;

public final class Roles {

    // Security role for bank employees
    public static final String EMPLOYEE = "EMPLOYEE";

    // Security role for bank customers
    public static final String CUSTOMER = "CUSTOMER";

    // Prevents instantiation of the constants class
    private Roles() {
    }
}