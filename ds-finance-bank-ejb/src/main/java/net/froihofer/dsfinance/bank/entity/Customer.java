package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;

    @OneToOne(optional = false)
    @JoinColumn(name = "personId", nullable = false, unique = true)
    private Person person;

    public Customer() {
    }

    public Customer(Person person) {
        this.person = person;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }
}