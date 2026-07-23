package br.com.personal4u.user_service.domain.model;

public class Address {
  private String street;
  private String city;
  private String state;
  private String zipCode;
  private String reference;

  public Address(String street, String city, String state, String zipCode, String reference) {
    this.street = street;
    this.city = city;
    this.state = state;
    this.zipCode = zipCode;
    this.reference = reference;
  }

  // Getters

  public String getStreet() {
    return street;
  }

  public String getCity() {
    return city;
  }

  public String getState() {
    return state;
  }

  public String getZipCode() {
    return zipCode;
  }

  public String getReference() {
    return reference;
  }

  // Setters

  public void setStreet(String street) {
    if (street == null || street.isBlank())
      throw new IllegalArgumentException("Street não pode ser nulo ou vazio");
    this.street = street;
  }

  public void setCity(String city) {
    if (city == null || city.isBlank())
      throw new IllegalArgumentException("City não pode ser nulo ou vazio");
    this.city = city;
  }

  public void setState(String state) {
    if (state == null || state.isBlank())
      throw new IllegalArgumentException("State não pode ser nulo ou vazio");
    this.state = state;
  }

  public void setZipCode(String zipCode) {
    if (zipCode == null || zipCode.isBlank())
      throw new IllegalArgumentException("ZipCode não pode ser nulo ou vazio");
    this.zipCode = zipCode;
  }

  public void setReference(String reference) {
    this.reference = reference;
  }

}
