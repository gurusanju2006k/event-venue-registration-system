package com.bms.evrms;

import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProjectRules {
    @Autowired
    VenueRepository venues;
    @Autowired
    EventRepository events;
    @Autowired
    SpeakerRepository speakers;
    @Autowired
    EventSessionRepository sessions;
    @Autowired
    RegistrationRepository registrations;

    private void fail(String message) {
        throw new ApiError(409, message);
    }

    private Event event(Long id) {
        return events.findById(id).orElseThrow(() -> new ApiError(404, "Event not found"));
    }

    private Venue venue(Long id) {
        return venues.findById(id).orElseThrow(() -> new ApiError(404, "Venue not found"));
    }

    // Add the capacities of the sessions belonging to this event.
    private int seats(Long eventId, Long excludedSession) {
        int total = 0;
        for (EventSession session : sessions.findAll()) {
            if (session.getEventId().equals(eventId)
                    && !Objects.equals(session.getSessionId(), excludedSession)) {
                total += session.getSessionCapacity();
            }
        }
        return total;
    }

    private int active(Long eventId, Long excludedRegistration) {
        int total = 0;
        for (Registration registration : registrations.findAll()) {
            if (registration.getEventId().equals(eventId)
                    && "ACTIVE".equals(registration.getRegistrationStatus())
                    && !Objects.equals(registration.getRegistrationId(), excludedRegistration)) {
                total++;
            }
        }
        return total;
    }

    public void check(Venue venue) {
        for (Venue other : venues.findAll()) {
            if (other.getVenueCode().equals(venue.getVenueCode())
                    && !Objects.equals(other.getVenueId(), venue.getVenueId())) {
                fail("Venue code already exists");
            }
        }
        for (EventSession session : sessions.findAll()) {
            if (Objects.equals(session.getVenueId(), venue.getVenueId())
                    && session.getSessionCapacity() > venue.getCapacity()) {
                fail("Venue capacity is below an assigned session capacity");
            }
        }
    }

    public void check(Speaker speaker) {
        for (Speaker other : speakers.findAll()) {
            if (other.getSpeakerCode().equals(speaker.getSpeakerCode())
                    && !Objects.equals(other.getSpeakerId(), speaker.getSpeakerId())) {
                fail("Speaker code already exists");
            }
        }
    }

    public void check(Event event) {
        if (event.getEndDate().isBefore(event.getStartDate())) {
            throw new ApiError(400, "End date must not be before start date");
        }
        for (Event other : events.findAll()) {
            if (other.getEventCode().equals(event.getEventCode())
                    && !Objects.equals(other.getEventId(), event.getEventId())) {
                fail("Event code already exists");
            }
        }
        for (EventSession session : sessions.findAll()) {
            if (Objects.equals(session.getEventId(), event.getEventId())
                    && (session.getStartDateTime().toLocalDate().isBefore(event.getStartDate())
                        || session.getEndDateTime().toLocalDate().isAfter(event.getEndDate()))) {
                fail("A session falls outside the event dates");
            }
        }
    }

    public void check(EventSession session) {
        Event event = event(session.getEventId());
        Venue venue = venue(session.getVenueId());
        if (!speakers.existsById(session.getSpeakerId())) {
            throw new ApiError(404, "Speaker not found");
        }
        if (!session.getStartDateTime().isBefore(session.getEndDateTime())) {
            throw new ApiError(400, "Session must start before it ends");
        }
        if (session.getStartDateTime().toLocalDate().isBefore(event.getStartDate())
                || session.getEndDateTime().toLocalDate().isAfter(event.getEndDate())) {
            fail("Session must be within event dates");
        }
        if (session.getSessionCapacity() > venue.getCapacity()) {
            fail("Session capacity exceeds venue capacity");
        }

        // Strict inequalities reject overlaps but permit back-to-back sessions.
        for (EventSession other : sessions.findAll()) {
            if (!Objects.equals(other.getSessionId(), session.getSessionId())
                    && session.getStartDateTime().isBefore(other.getEndDateTime())
                    && session.getEndDateTime().isAfter(other.getStartDateTime())) {
                if (other.getVenueId().equals(session.getVenueId())) {
                    fail("Venue is already booked");
                }
                if (other.getSpeakerId().equals(session.getSpeakerId())) {
                    fail("Speaker is already booked");
                }
            }
        }
        if (session.getSessionId() != null) {
            EventSession old = sessions.findById(session.getSessionId())
                    .orElseThrow(() -> new ApiError(404, "Session not found"));
            if (!old.getEventId().equals(session.getEventId())
                    && seats(old.getEventId(), session.getSessionId()) < active(old.getEventId(), null)) {
                fail("Moving session would leave too few seats");
            }
        }
        int newCapacity = seats(session.getEventId(), session.getSessionId())
                + session.getSessionCapacity();
        if (newCapacity < active(session.getEventId(), null)) {
            fail("Session change would leave too few seats");
        }
    }

    public void check(Registration registration) {
        Event event = event(registration.getEventId());
        if ("ACTIVE".equals(registration.getRegistrationStatus())) {
            Registration old = null;
            if (registration.getRegistrationId() != null) {
                old = registrations.findById(registration.getRegistrationId()).orElse(null);
            }
            boolean alreadyActive = old != null
                    && "ACTIVE".equals(old.getRegistrationStatus())
                    && old.getEventId().equals(registration.getEventId());
            if (!alreadyActive && !"OPEN".equals(event.getEventStatus())) {
                fail("Event must be OPEN for a new active registration");
            }
            if (active(registration.getEventId(), registration.getRegistrationId())
                    >= seats(registration.getEventId(), null)) {
                fail("Event is full");
            }
        }
    }

    public void checkDelete(Venue venue) {
        for (EventSession session : sessions.findAll()) {
            if (session.getVenueId().equals(venue.getVenueId())) {
                fail("Venue is used by a session");
            }
        }
    }

    public void checkDelete(Speaker speaker) {
        for (EventSession session : sessions.findAll()) {
            if (session.getSpeakerId().equals(speaker.getSpeakerId())) {
                fail("Speaker is used by a session");
            }
        }
    }

    public void checkDelete(Event event) {
        for (EventSession session : sessions.findAll()) {
            if (session.getEventId().equals(event.getEventId())) {
                fail("Event has sessions");
            }
        }
        for (Registration registration : registrations.findAll()) {
            if (registration.getEventId().equals(event.getEventId())) {
                fail("Event has registrations");
            }
        }
    }

    public void checkDelete(EventSession session) {
        if (seats(session.getEventId(), session.getSessionId()) < active(session.getEventId(), null)) {
            fail("Deleting session would leave too few seats");
        }
    }

    public void checkDelete(Registration registration) {
        // Physical deletion of registrations is permitted.
    }
}
