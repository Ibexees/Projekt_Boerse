package net.froihofer.dsfinance.bank.entity;

import common.enums.CountryCode;
import jakarta.persistence.*;

@Entity
@Table(name = "Address")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CountryCode countryCode;

    private String city;
    private String street;
    private String number;

    public Address() {
    }

    public Address(CountryCode countryCode, String city,
                   String street, String number) {
        this.countryCode = countryCode;
        this.city = city;
        this.street = street;
        this.number = number;
    }

    public Long getAddressId() {
        return addressId;
    }

    public CountryCode getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(CountryCode countryCode) {
        this.countryCode = countryCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }
}