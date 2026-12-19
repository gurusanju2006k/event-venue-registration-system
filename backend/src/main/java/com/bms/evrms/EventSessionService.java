package com.bms.evrms;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventSessionService {
  @Autowired
  private EventSessionRepository repository;
  @Autowired
  private ProjectRules rules;

  public List<EventSession> getAll() {
    return repository.findAll();
  }

  public EventSession get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ApiError(404, "EventSession not found"));
  }

  @Transactional
  public EventSession create(EventSession input) {
    input.setSessionId(null);
    rules.check(input);
    return repository.save(input);
  }

  @Transactional
  public EventSession update(Long id, EventSession input) {
    EventSession current = get(id);
    input.setSessionId(id);
    rules.check(input);
    current.setEventId(input.getEventId());
    current.setVenueId(input.getVenueId());
    current.setSpeakerId(input.getSpeakerId());
    current.setSessionTitle(input.getSessionTitle());
    current.setStartDateTime(input.getStartDateTime());
    current.setEndDateTime(input.getEndDateTime());
    current.setSessionCapacity(input.getSessionCapacity());
    return repository.save(current);
  }

  @Transactional
  public void delete(Long id) {
    EventSession item = get(id);
    rules.checkDelete(item);
    repository.delete(item);
  }
}
