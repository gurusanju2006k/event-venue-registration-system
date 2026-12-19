package com.bms.evrms;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "registrations")
public class Registration {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long registrationId;

  @NotNull
  @Positive
  private Long eventId;

  @Pattern(regexp = "ATT-[0-9]{3,}|")
  private String attendeeCode;

  @NotNull private LocalDate registrationDate;

  @NotBlank
  @Pattern(regexp = "ACTIVE|CANCELLED")
  private String registrationStatus;

  public Long getRegistrationId() {
    return registrationId;
  }

  public void setRegistrationId(Long value) {
    this.registrationId = value;
  }

  public Long getEventId() {
    return eventId;
  }

  public void setEventId(Long value) {
    this.eventId = value;
  }

  public String getAttendeeCode() {
    return attendeeCode;
  }

  public void setAttendeeCode(String value) {
    this.attendeeCode = value;
  }

  public LocalDate getRegistrationDate() {
    return registrationDate;
  }

  public void setRegistrationDate(LocalDate value) {
    this.registrationDate = value;
  }

  public String getRegistrationStatus() {
    return registrationStatus;
  }

  public void setRegistrationStatus(String value) {
    this.registrationStatus = value;
  }
}
