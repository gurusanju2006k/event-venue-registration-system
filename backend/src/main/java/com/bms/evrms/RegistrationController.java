package com.bms.evrms;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {
  @Autowired
  private RegistrationService service;

  @GetMapping
  public List<Registration> getAll() {
    return service.getAll();
  }

  @GetMapping("/{id}")
  public Registration get(@PathVariable Long id) {
    return service.get(id);
  }

  @PostMapping
  public ResponseEntity<Registration> create(@Valid @RequestBody Registration input) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(input));
  }

  @PutMapping("/{id}")
  public Registration update(@PathVariable Long id, @Valid @RequestBody Registration input) {
    return service.update(id, input);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
