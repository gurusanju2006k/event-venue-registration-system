package com.bms.evrms;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
public class EventSessionController {
  @Autowired
  private EventSessionService service;

  @GetMapping
  public List<EventSession> getAll() {
    return service.getAll();
  }

  @GetMapping("/{id}")
  public EventSession get(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping
  public ResponseEntity<EventSession> create(@Valid @RequestBody EventSession input) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input));
  }

  @PutMapping("/{id}")
  public EventSession update(@PathVariable Long id, @Valid @RequestBody EventSession input) {
    return service.update(id, input);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
