package com.bms.evrms;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {
  @Autowired
  private EventService service;

  @GetMapping
  public List<Event> getAll() {
    return service.getAll();
  }

  @GetMapping("/{id}")
  public Event get(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping
  public ResponseEntity<Event> create(@Valid @RequestBody Event input) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input));
  }

  @PutMapping("/{id}")
  public Event update(@PathVariable Long id, @Valid @RequestBody Event input) {
    return service.update(id, input);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
