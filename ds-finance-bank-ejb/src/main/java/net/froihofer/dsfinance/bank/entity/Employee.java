package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Employee")
public class Employee {

    @Id
    private Long personId;

    @MapsId // Uses Person's ID as Employee's primary key
    @OneToOne(optional = false) // Requires exactly one Person
    @JoinColumn(name = "personId", nullable = false) // Foreign key in Employee table
    private Person person;

    private String department;

    public Employee() {
    }

    public Employee(Person person, String department) {
        this.person = person;
        this.department = department;
    }

    public Long getPersonId() {
        return personId;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}