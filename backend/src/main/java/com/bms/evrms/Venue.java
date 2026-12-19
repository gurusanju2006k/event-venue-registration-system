package com.bms.evrms;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "venues")
public class Venue {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long venueId;

  @NotBlank
  @Size(max = 30)
  private String venueCode;

  @NotBlank
  @Size(max = 100)
  private String venueName;

  @NotBlank
  @Size(max = 200)
  private String address;

  @NotBlank
  @Size(max = 100)
  private String city;

  @NotNull
  @Positive
  private Integer capacity;

  @Size(max = 2000)
  private String facilities;

  public Long getVenueId() {
    return venueId;
  }

  public void setVenueId(Long value) {
    this.venueId = value;
  }

  public String getVenueCode() {
    return venueCode;
  }

  public void setVenueCode(String value) {
    this.venueCode = value;
  }

  public String getVenueName() {
    return venueName;
  }

  public void setVenueName(String value) {
    this.venueName = value;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String value) {
    this.address = value;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String value) {
    this.city = value;
  }

  public Integer getCapacity() {
    return capacity;
  }

  public void setCapacity(Integer value) {
    this.capacity = value;
  }

  public String getFacilities() {
    return facilities;
  }

  public void setFacilities(String value) {
    this.facilities = value;
  }
}
