package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "PersonRole")
public class PersonRole {

    // Uses the composite primary key defined in PersonRoleId
    @EmbeddedId
    private PersonRoleId id;

    // Maps personId from the composite key to Person's primary key
    @MapsId("personId")

    // One Person can have multiple roles
    @ManyToOne(optional = false)

    // Defines the mandatory foreign key
    @JoinColumn(name = "personId", nullable = false)
    private Person person;

    // Default constructor required by JPA
    public PersonRole() {
    }

    public PersonRole(Person person, String role) {
        this.person = person;
        this.id = new PersonRoleId(person.getPersonId(), role);
    }

    // No setter: the primary key must not change after persistence
    public PersonRoleId getId() {
        return id;
    }

    // No setter: Person is part of the primary key
    public Person getPerson() {
        return person;
    }
}