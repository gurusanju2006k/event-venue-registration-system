package com.bms.evrms;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// This suite deletes rows. It is opt-in and will only clean a database named evrms_test.
@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
@SpringBootTest
class MySqlIntegrationTest {
  @Autowired VenueRepository venues;
  @Autowired SpeakerRepository speakers;
  @Autowired EventRepository events;
  @Autowired EventSessionRepository sessions;
  @Autowired RegistrationRepository registrations;
  @Autowired VenueService venueService;
  @Autowired SpeakerService speakerService;
  @Autowired EventService eventService;
  @Autowired EventSessionService sessionService;
  @Autowired RegistrationService registrationService;

  @BeforeEach
  void cleanTestDatabase() {
    String url = System.getenv("DB_URL");
    if (url == null || !url.matches("jdbc:mysql://[^/]+/evrms_test(\\?.*)?"))
      throw new IllegalStateException("Tests may only clear the evrms_test database");
    registrations.deleteAll();
    sessions.deleteAll();
    events.deleteAll();
    speakers.deleteAll();
    venues.deleteAll();
  }

  Venue venue(String code) {
    Venue v = new Venue();
    v.setVenueCode(code);
    v.setVenueName(code);
    v.setAddress("Public campus hall");
    v.setCity("Bengaluru");
    v.setCapacity(3);
    return venueService.create(v);
  }

  Speaker speaker() {
    Speaker s = new Speaker();
    s.setOrganisation("Fictional institute");
    s.setExpertise("Science");
    return speakerService.create(s);
  }

  Event event() {
    Event e = new Event();
    e.setEventCode("EVT-001");
    e.setEventName("Ideas");
    e.setEventType("Workshop");
    e.setStartDate(LocalDate.of(2027, 3, 1));
    e.setEndDate(e.getStartDate());
    e.setEventStatus("OPEN");
    return eventService.create(e);
  }

  EventSession session(Event e, Venue v, Speaker s, String start, String end, int capacity) {
    EventSession x = new EventSession();
    x.setEventId(e.getEventId());
    x.setVenueId(v.getVenueId());
    x.setSpeakerId(s.getSpeakerId());
    x.setSessionTitle("Ideas session");
    x.setStartDateTime(LocalDateTime.parse("2027-03-01T" + start + ":00"));
    x.setEndDateTime(LocalDateTime.parse("2027-03-01T" + end + ":00"));
    x.setSessionCapacity(capacity);
    return x;
  }

  Registration register(Event e) {
    Registration r = new Registration();
    r.setEventId(e.getEventId());
    r.setRegistrationDate(LocalDate.of(2027, 3, 1));
    r.setRegistrationStatus("ACTIVE");
    return registrationService.create(r);
  }

  @Test
  void demoScenario() {
    Venue a = venue("HALL-A"), b = venue("HALL-B");
    Speaker s1 = speaker(), s2 = speaker();
    Event e = event();
    EventSession first = sessionService.create(session(e, a, s1, "10:00", "11:00", 2));
    assertEquals(
        409,
        assertThrows(
                ApiError.class, () -> sessionService.create(session(e, a, s2, "10:30", "11:30", 1)))
            .getStatus());
    assertEquals(
        409,
        assertThrows(
                ApiError.class, () -> sessionService.create(session(e, b, s1, "10:30", "11:30", 1)))
            .getStatus());
    EventSession boundary = sessionService.create(session(e, a, s1, "11:00", "12:00", 1));
    sessionService.delete(boundary.getSessionId());
    Registration r1 = register(e), r2 = register(e);
    assertNotNull(r2.getAttendeeCode());
    assertThrows(ApiError.class, () -> register(e));
    r1.setRegistrationStatus("CANCELLED");
    registrationService.update(r1.getRegistrationId(), r1);
    register(e);
    e.setStartDate(e.getStartDate().plusDays(1));
    e.setEndDate(e.getEndDate().plusDays(1));
    assertThrows(ApiError.class, () -> eventService.update(e.getEventId(), e));
    assertEquals(LocalDate.of(2027, 3, 1), eventService.get(e.getEventId()).getStartDate());
    assertThrows(ApiError.class, () -> venueService.delete(a.getVenueId()));
    assertNotNull(sessionService.get(first.getSessionId()));
  }
}
