package com.bms.evrms;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpeakerService {
  @Autowired
  private SpeakerRepository repository;
  @Autowired
  private ProjectRules rules;

  public List<Speaker> getAll() {
    return repository.findAll();
  }

  public Speaker get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ApiError(404, "Speaker not found"));
  }

  @Transactional
  public Speaker create(Speaker input) {
    input.setSpeakerId(null);
    if (input.getSpeakerCode() == null || input.getSpeakerCode().isBlank())
      input.setSpeakerCode(nextCode());
    rules.check(input);
    return repository.save(input);
  }

  @Transactional
  public Speaker update(Long id, Speaker input) {
    Speaker current = get(id);
    input.setSpeakerId(id);
    if (input.getSpeakerCode() == null || input.getSpeakerCode().isBlank())
      input.setSpeakerCode(current.getSpeakerCode());
    rules.check(input);
    current.setSpeakerCode(input.getSpeakerCode());
    current.setOrganisation(input.getOrganisation());
    current.setExpertise(input.getExpertise());
    return repository.save(current);
  }

  private String nextCode() {
    int max = 0;
    for (Speaker item : repository.findAll()) {
      String code = item.getSpeakerCode();
      if (code != null && code.matches("SPK-[0-9]+")) {
        try {
          max = Math.max(max, Integer.parseInt(code.substring(4)));
        } catch (NumberFormatException ignored) {
        }
      }
    }
    return String.format("SPK-%03d", max + 1);
  }

  @Transactional
  public void delete(Long id) {
    Speaker item = get(id);
    rules.checkDelete(item);
    repository.delete(item);
  }
}
