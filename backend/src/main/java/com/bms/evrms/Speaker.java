package com.bms.evrms;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;

@Entity
@Table(name = "speakers")
public class Speaker {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long speakerId;

  @Size(max = 30)
  private String speakerCode;

  @NotBlank
  @Size(max = 100)
  private String organisation;

  @NotBlank
  @Size(max = 500)
  private String expertise;

  public Long getSpeakerId() {
    return speakerId;
  }

  public void setSpeakerId(Long value) {
    this.speakerId = value;
  }

  public String getSpeakerCode() {
    return speakerCode;
  }

  public void setSpeakerCode(String value) {
    this.speakerCode = value;
  }

  public String getOrganisation() {
    return organisation;
  }

  public void setOrganisation(String value) {
    this.organisation = value;
  }

  public String getExpertise() {
    return expertise;
  }

  public void setExpertise(String value) {
    this.expertise = value;
  }
}
