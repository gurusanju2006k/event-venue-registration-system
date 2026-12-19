package com.bms.evrms;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProjectRulesTest {
  ProjectRules rules;
  EventSessionRepository sessions;
  EventRepository events;
  VenueRepository venues;
  SpeakerRepository speakers;
  RegistrationRepository registrations;

  @BeforeEach
  void setup() {
    rules = new ProjectRules();
    sessions = mock(EventSessionRepository.class);
    events = mock(EventRepository.class);
    venues = mock(VenueRepository.class);
    speakers = mock(SpeakerRepository.class);
    registrations = mock(RegistrationRepository.class);
    rules.sessions = sessions;
    rules.events = events;
    rules.venues = venues;
    rules.speakers = speakers;
    rules.registrations = registrations;
    Event e = event();
    Venue v = new Venue();
    v.setVenueId(1L);
    v.setCapacity(3);
    when(events.findById(1L)).thenReturn(Optional.of(e));
    when(venues.findById(1L)).thenReturn(Optional.of(v));
    when(speakers.existsById(1L)).thenReturn(true);
    when(speakers.existsById(2L)).thenReturn(true);
  }

  Event event() {
    Event e = new Event();
    e.setEventId(1L);
    e.setEventCode("EVT-001");
    e.setEventStatus("OPEN");
    e.setStartDate(LocalDate.of(2027, 3, 1));
    e.setEndDate(LocalDate.of(2027, 3, 1));
    return e;
  }

  EventSession session(Long id, Long venue, Long speaker, String start, String end, int cap) {
    EventSession s = new EventSession();
    s.setSessionId(id);
    s.setEventId(1L);
    s.setVenueId(venue);
    s.setSpeakerId(speaker);
    s.setStartDateTime(LocalDateTime.parse("2027-03-01T" + start + ":00"));
    s.setEndDateTime(LocalDateTime.parse("2027-03-01T" + end + ":00"));
    s.setSessionCapacity(cap);
    return s;
  }

  Registration registration(Long id, String status) {
    Registration r = new Registration();
    r.setRegistrationId(id);
    r.setEventId(1L);
    r.setRegistrationStatus(status);
    return r;
  }

  @Test
  void rejectsOverlappingVenue() {
    EventSession old = session(10L, 1L, 1L, "10:00", "11:00", 2);
    when(sessions.findAll()).thenReturn(List.of(old));
    ApiError error =
        assertThrows(ApiError.class, () -> rules.check(session(null, 1L, 2L, "10:30", "11:30", 2)));
    assertEquals("Venue is already booked", error.getMessage());
  }

  @Test
  void rejectsOverlappingSpeaker() {
    Venue v = new Venue();
    v.setCapacity(3);
    when(venues.findById(2L)).thenReturn(Optional.of(v));
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    ApiError e =
        assertThrows(ApiError.class, () -> rules.check(session(null, 2L, 1L, "10:30", "11:30", 2)));
    assertEquals("Speaker is already booked", e.getMessage());
  }

  @Test
  void acceptsBackToBack() {
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    assertDoesNotThrow(() -> rules.check(session(null, 1L, 1L, "11:00", "12:00", 1)));
  }

  @Test
  void excludesEditedSession() {
    EventSession same = session(10L, 1L, 1L, "10:00", "11:00", 2);
    when(sessions.findAll()).thenReturn(List.of(same));
    when(sessions.findById(10L)).thenReturn(Optional.of(same));
    assertDoesNotThrow(() -> rules.check(same));
  }

  @Test
  void rejectsCapacityAboveVenue() {
    ApiError e =
        assertThrows(ApiError.class, () -> rules.check(session(null, 1L, 1L, "10:00", "11:00", 4)));
    assertEquals("Session capacity exceeds venue capacity", e.getMessage());
  }

  @Test
  void rejectsInvalidDates() {
    Event e = event();
    e.setEndDate(e.getStartDate().minusDays(1));
    assertEquals(400, assertThrows(ApiError.class, () -> rules.check(e)).getStatus());
  }

  @Test
  void rejectsEventDatesExcludingSession() {
    Event e = event();
    e.setStartDate(e.getStartDate().plusDays(1));
    e.setEndDate(e.getEndDate().plusDays(1));
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    assertThrows(ApiError.class, () -> rules.check(e));
  }

  @Test
  void rejectsFullEvent() {
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    when(registrations.findAll())
        .thenReturn(List.of(registration(1L, "ACTIVE"), registration(2L, "ACTIVE")));
    assertEquals(
        "Event is full",
        assertThrows(ApiError.class, () -> rules.check(registration(null, "ACTIVE"))).getMessage());
  }

  @Test
  void cancelledRegistrationFreesSeat() {
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    when(registrations.findAll())
        .thenReturn(List.of(registration(1L, "ACTIVE"), registration(2L, "CANCELLED")));
    assertDoesNotThrow(() -> rules.check(registration(null, "ACTIVE")));
  }

  @Test
  void activeEditAtFullCapacityAllowed() {
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    Registration a = registration(1L, "ACTIVE");
    when(registrations.findAll()).thenReturn(List.of(a, registration(2L, "ACTIVE")));
    when(registrations.findById(1L)).thenReturn(Optional.of(a));
    assertDoesNotThrow(() -> rules.check(a));
  }

  @Test
  void rejectSessionDeletionBelowActiveCount() {
    EventSession s = session(10L, 1L, 1L, "10:00", "11:00", 2);
    when(sessions.findAll()).thenReturn(List.of(s));
    when(registrations.findAll()).thenReturn(List.of(registration(1L, "ACTIVE")));
    assertThrows(ApiError.class, () -> rules.checkDelete(s));
  }

  @Test
  void rejectsDeletionOfReferencedVenue() {
    Venue v = new Venue();
    v.setVenueId(1L);
    when(sessions.findAll()).thenReturn(List.of(session(10L, 1L, 1L, "10:00", "11:00", 2)));
    assertThrows(ApiError.class, () -> rules.checkDelete(v));
  }

  @Test
  void duplicateEventCodeRejected() {
    Event e = event();
    e.setEventId(null);
    when(events.findAll()).thenReturn(List.of(event()));
    assertThrows(ApiError.class, () -> rules.check(e));
  }

  @Test
  void closedEventRejectsNewRegistration() {
    Event e = event();
    e.setEventStatus("PLANNED");
    when(events.findById(1L)).thenReturn(Optional.of(e));
    assertThrows(ApiError.class, () -> rules.check(registration(null, "ACTIVE")));
  }
}
