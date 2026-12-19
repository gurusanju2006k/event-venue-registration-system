package com.bms.evrms;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
  
@Entity
@Table(name = "events")
public class Event {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long eventId;

  @NotBlank
  @Size(max = 30)
  private String eventCode;

  @NotBlank
  @Size(max = 100)
  private String eventName;

  @NotBlank
  @Size(max = 100)
  private String eventType;

  @NotNull private LocalDate startDate;
  @NotNull private LocalDate endDate;

  @Size(max = 2000)
  private String description;

  @NotBlank
  @Pattern(regexp = "PLANNED|OPEN|COMPLETED|CANCELLED")
  private String eventStatus;

  public Long getEventId() {
    return eventId;
  }

  public void setEventId(Long value) {
    this.eventId = value;
  }

  public String getEventCode() {
    return eventCode;
  }

  public void setEventCode(String value) {
    this.eventCode = value;
  }

  public String getEventName() {
    return eventName;
  }

  public void setEventName(String value) {
    this.eventName = value;
  }

  public String getEventType() {
    return eventType;
  }

  public void setEventType(String value) {
    this.eventType = value;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public void setStartDate(LocalDate value) {
    this.startDate = value;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public void setEndDate(LocalDate value) {
    this.endDate = value;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    this.description = value;
  }

  public String getEventStatus() {
    return eventStatus;
  }

  public void setEventStatus(String value) {
    this.eventStatus = value;
  }
}
