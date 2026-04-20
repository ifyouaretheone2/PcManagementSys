package com.wodima.parts.web;

import com.wodima.parts.model.Part;
import com.wodima.parts.service.PartService;
import com.wodima.parts.web.dto.PartUpsertRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parts")
@CrossOrigin(origins = "*")
public class PartController {
  private final PartService service;

  public PartController(PartService service) {
    this.service = service;
  }

  @GetMapping
  public List<Part> list(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "category", required = false) String category,
      @RequestParam(name = "minStock", required = false) Integer minStock) {
    return service.list(keyword, category, minStock);
  }

  @PostMapping
  public Part create(@Valid @RequestBody PartUpsertRequest req) {
    return service.create(req);
  }

  @PutMapping("/{id}")
  public Part update(@PathVariable(name = "id") String id, @Valid @RequestBody PartUpsertRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable(name = "id") String id) {
    service.delete(id);
  }
}

