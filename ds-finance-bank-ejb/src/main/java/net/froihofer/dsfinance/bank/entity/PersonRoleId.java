package net.froihofer.dsfinance.bank.entity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;
import java.io.Serializable;
import java.util.Objects;

// Composite primary key
@Embeddable
public class PersonRoleId implements Serializable {

    @Column(nullable = false)
    private Long personId;

    @Column(nullable = false)
    private String role;

    public PersonRoleId() {
    }

    public PersonRoleId(Long personId, String role) {
        this.personId = personId;
        this.role = role;
    }

    public Long getPersonId() {
        return personId;
    }

    public String getRole() {
        return role;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PersonRoleId other)) return false;

        return Objects.equals(personId, other.personId)
                && Objects.equals(role, other.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(personId, role);
    }
}