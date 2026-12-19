package com.bms.evrms;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VenueService {
  @Autowired
  private VenueRepository repository;
  @Autowired
  private ProjectRules rules;

  public List<Venue> getAll() {
    return repository.findAll();
  }

  public Venue get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ApiError(404, "Venue not found"));
  }

  @Transactional
  public Venue create(Venue input) {
    input.setVenueId(null);
    rules.check(input);
    return repository.save(input);
  }

  @Transactional
  public Venue update(Long id, Venue input) {
    Venue current = get(id);
    input.setVenueId(id);
    rules.check(input);
    current.setVenueCode(input.getVenueCode());
    current.setVenueName(input.getVenueName());
    current.setAddress(input.getAddress());
    current.setCity(input.getCity());
    current.setCapacity(input.getCapacity());
    current.setFacilities(input.getFacilities());
    return repository.save(current);
  }

  @Transactional
  public void delete(Long id) {
    Venue item = get(id);
    rules.checkDelete(item);
    repository.delete(item);
  }
}
