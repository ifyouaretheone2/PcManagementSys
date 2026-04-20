package com.wodima.parts.service;

import com.wodima.parts.model.Part;
import com.wodima.parts.storage.PartStore;
import com.wodima.parts.web.dto.PartUpsertRequest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PartService {
  private final PartStore store;

  public PartService(PartStore store) {
    this.store = store;
  }

  public List<Part> list(String keyword, String category, Integer minStock) {
    List<Part> all = store.loadAll();
    List<Part> result = new ArrayList<>();

    String kw = keyword == null ? null : keyword.trim().toLowerCase(Locale.ROOT);
    String cat = category == null ? null : category.trim();
    Integer min = minStock;

    for (Part p : all) {
      if (cat != null && !cat.isBlank() && !Objects.equals(cat, p.getCategory())) {
        continue;
      }
      if (min != null && (p.getStock() == null || p.getStock() < min)) {
        continue;
      }
      if (kw != null && !kw.isBlank()) {
        String hay =
            String.join(
                    " ",
                    safe(p.getName()),
                    safe(p.getBrand()),
                    safe(p.getModel()),
                    safe(p.getCategory()),
                    safe(p.getLocation()))
                .toLowerCase(Locale.ROOT);
        if (!hay.contains(kw)) {
          continue;
        }
      }
      result.add(p);
    }

    result.sort(Comparator.comparing(Part::getUpdatedAt, Comparator.nullsLast(String::compareTo)).reversed());
    return result;
  }

  public Part create(PartUpsertRequest req) {
    List<Part> all = store.loadAll();

    Part p = new Part();
    p.setId(UUID.randomUUID().toString());
    p.setName(req.getName().trim());
    p.setCategory(req.getCategory().trim());
    p.setBrand(trimToNull(req.getBrand()));
    p.setModel(trimToNull(req.getModel()));
    p.setPrice(req.getPrice());
    p.setStock(req.getStock());
    p.setLocation(trimToNull(req.getLocation()));
    p.setRemark(trimToNull(req.getRemark()));
    String now = Instant.now().toString();
    p.setCreatedAt(now);
    p.setUpdatedAt(now);

    all.add(p);
    store.saveAll(all);
    return p;
  }

  public Part update(String id, PartUpsertRequest req) {
    List<Part> all = store.loadAll();
    Part found = null;
    for (Part p : all) {
      if (Objects.equals(p.getId(), id)) {
        found = p;
        break;
      }
    }
    if (found == null) {
      throw new NotFoundException("未找到该配件: " + id);
    }

    found.setName(req.getName().trim());
    found.setCategory(req.getCategory().trim());
    found.setBrand(trimToNull(req.getBrand()));
    found.setModel(trimToNull(req.getModel()));
    found.setPrice(req.getPrice());
    found.setStock(req.getStock());
    found.setLocation(trimToNull(req.getLocation()));
    found.setRemark(trimToNull(req.getRemark()));
    found.setUpdatedAt(Instant.now().toString());

    store.saveAll(all);
    return found;
  }

  public void delete(String id) {
    List<Part> all = store.loadAll();
    boolean removed = all.removeIf(p -> Objects.equals(p.getId(), id));
    if (!removed) {
      throw new NotFoundException("未找到该配件: " + id);
    }
    store.saveAll(all);
  }

  private static String safe(String s) {
    return s == null ? "" : s;
  }

  private static String trimToNull(String s) {
    if (s == null) return null;
    String t = s.trim();
    return t.isBlank() ? null : t;
  }
}

