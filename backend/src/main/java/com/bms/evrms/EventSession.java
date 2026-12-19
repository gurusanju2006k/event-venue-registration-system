package com.bms.evrms;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "event_sessions")
public class EventSession {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long sessionId;

  @NotNull
  @Positive
  private Long eventId;
  @NotNull
  @Positive
  private Long venueId;
  @NotNull
  @Positive
  private Long speakerId;

  @NotBlank
  @Size(max = 150)
  private String sessionTitle;

  @NotNull private LocalDateTime startDateTime;
  @NotNull private LocalDateTime endDateTime;
  @NotNull
  @Positive
  private Integer sessionCapacity;

  public Long getSessionId() {
    return sessionId;
  }

  public void setSessionId(Long value) {
    this.sessionId = value;
  }

  public Long getEventId() {
    return eventId;
  }

  public void setEventId(Long value) {
    this.eventId = value;
  }

  public Long getVenueId() {
    return venueId;
  }

  public void setVenueId(Long value) {
    this.venueId = value;
  }

  public Long getSpeakerId() {
    return speakerId;
  }

  public void setSpeakerId(Long value) {
    this.speakerId = value;
  }

  public String getSessionTitle() {
    return sessionTitle;
  }

  public void setSessionTitle(String value) {
    this.sessionTitle = value;
  }

  public LocalDateTime getStartDateTime() {
    return startDateTime;
  }

  public void setStartDateTime(LocalDateTime value) {
    this.startDateTime = value;
  }

  public LocalDateTime getEndDateTime() {
    return endDateTime;
  }

  public void setEndDateTime(LocalDateTime value) {
    this.endDateTime = value;
  }

  public Integer getSessionCapacity() {
    return sessionCapacity;
  }

  public void setSessionCapacity(Integer value) {
    this.sessionCapacity = value;
  }
}
