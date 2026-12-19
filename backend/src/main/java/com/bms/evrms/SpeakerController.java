package com.bms.evrms;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/speakers")
public class SpeakerController {
  @Autowired
  private SpeakerService service;

  @GetMapping
  public List<Speaker> getAll() {
    return service.getAll();
  }

  @GetMapping("/{id}")
  public Speaker get(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping
  public ResponseEntity<Speaker> create(@Valid @RequestBody Speaker input) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input));
  }

  @PutMapping("/{id}")
  public Speaker update(@PathVariable Long id, @Valid @RequestBody Speaker input) {
    return service.update(id, input);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
