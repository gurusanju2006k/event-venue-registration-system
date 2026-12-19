package com.bms.evrms;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
  @Autowired
  private EventRepository repository;
  @Autowired
  private ProjectRules rules;

  public List<Event> getAll() {
    return repository.findAll();
  }

  public Event get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ApiError(404, "Event not found"));
  }

  @Transactional
  public Event create(Event input) {
    input.setEventId(null);
    rules.check(input);
    return repository.save(input);
  }

  @Transactional
  public Event update(Long id, Event input) {
    Event current = get(id);
    input.setEventId(id);
    rules.check(input);
    current.setEventCode(input.getEventCode());
    current.setEventName(input.getEventName());
    current.setEventType(input.getEventType());
    current.setStartDate(input.getStartDate());
    current.setEndDate(input.getEndDate());
    current.setDescription(input.getDescription());
    current.setEventStatus(input.getEventStatus());
    return repository.save(current);
  }

  @Transactional
  public void delete(Long id) {
    Event item = get(id);
    rules.checkDelete(item);
    repository.delete(item);
  }
}
