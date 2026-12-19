package com.bms.evrms;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
  @Autowired
  private RegistrationRepository repository;
  @Autowired
  private ProjectRules rules;

  public List<Registration> getAll() {
    return repository.findAll();
  }

  public Registration get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ApiError(404, "Registration not found"));
  }

  @Transactional
  public Registration create(Registration input) {
    input.setRegistrationId(null);
    if (input.getAttendeeCode() == null || input.getAttendeeCode().isBlank())
      input.setAttendeeCode(nextCode());
    rules.check(input);
    return repository.save(input);
  }

  @Transactional
  public Registration update(Long id, Registration input) {
    Registration current = get(id);
    input.setRegistrationId(id);
    if (input.getAttendeeCode() == null || input.getAttendeeCode().isBlank())
      input.setAttendeeCode(current.getAttendeeCode());
    rules.check(input);
    current.setEventId(input.getEventId());
    current.setAttendeeCode(input.getAttendeeCode());
    current.setRegistrationDate(input.getRegistrationDate());
    current.setRegistrationStatus(input.getRegistrationStatus());
    return repository.save(current);
  }

  private String nextCode() {
    int max = 0;
    for (Registration item : repository.findAll()) {
      String code = item.getAttendeeCode();
      if (code != null && code.matches("ATT-[0-9]+")) {
        try {
          max = Math.max(max, Integer.parseInt(code.substring(4)));
        } catch (NumberFormatException ignored) {
        }
      }
    }
    return String.format("ATT-%03d", max + 1);
  }

  @Transactional
  public void delete(Long id) {
    Registration item = get(id);
    rules.checkDelete(item);
    repository.delete(item);
  }
}
