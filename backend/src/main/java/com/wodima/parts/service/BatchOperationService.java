package com.wodima.parts.service;

import com.wodima.parts.model.Part;
import com.wodima.parts.model.TransactionType;
import com.wodima.parts.storage.PartStore;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class BatchOperationService {
  private final PartStore partStore;
  private final StockTransactionService transactionService;

  public BatchOperationService(PartStore partStore, StockTransactionService transactionService) {
    this.partStore = partStore;
    this.transactionService = transactionService;
  }

  public BatchResult batchDelete(List<String> ids) {
    List<Part> parts = partStore.loadAll();
    List<Part> remaining = new ArrayList<>();
    List<String> deleted = new ArrayList<>();
    List<String> notFound = new ArrayList<>();

    for (Part p : parts) {
      if (ids.contains(p.getId())) {
        deleted.add(p.getId());
      } else {
        remaining.add(p);
      }
    }

    for (String id : ids) {
      if (!deleted.contains(id)) {
        notFound.add(id);
      }
    }

    partStore.saveAll(remaining);
    return new BatchResult(deleted.size(), notFound);
  }

  public BatchResult batchAdjustStock(List<String> partIds, int targetStock, String operator, String remark) {
    List<Part> parts = partStore.loadAll();
    List<String> updated = new ArrayList<>();
    List<String> notFound = new ArrayList<>();

    for (Part part : parts) {
      if (partIds.contains(part.getId())) {
        int oldStock = part.getStock() == null ? 0 : part.getStock();
        if (oldStock != targetStock) {
          TransactionType type = targetStock > oldStock ? TransactionType.IN : TransactionType.OUT;
          int quantity = Math.abs(targetStock - oldStock);
          part.setStock(targetStock);
          part.setUpdatedAt(Instant.now().toString());

          transactionService.createManualTransaction(
              part.getId(),
              part.getName(),
              part.getCategory(),
              type,
              quantity,
              oldStock,
              targetStock,
              "批量调整库存",
              operator,
              remark);
        }
        updated.add(part.getId());
      }
    }

    for (String id : partIds) {
      if (!updated.contains(id)) {
        notFound.add(id);
      }
    }

    partStore.saveAll(parts);
    return new BatchResult(updated.size(), notFound);
  }

  public BatchResult batchUpdateField(List<String> partIds, String fieldName, String value, String operator, String remark) {
    List<Part> parts = partStore.loadAll();
    List<String> updated = new ArrayList<>();
    List<String> notFound = new ArrayList<>();
    String now = Instant.now().toString();

    for (Part part : parts) {
      if (partIds.contains(part.getId())) {
        boolean changed = false;
        switch (fieldName) {
          case "category":
            if (!Objects.equals(part.getCategory(), value)) {
              part.setCategory(value);
              changed = true;
            }
            break;
          case "location":
            if (!Objects.equals(part.getLocation(), value)) {
              part.setLocation(value);
              changed = true;
            }
            break;
          case "brand":
            if (!Objects.equals(part.getBrand(), value)) {
              part.setBrand(value);
              changed = true;
            }
            break;
          default:
            throw new IllegalArgumentException("不支持的字段: " + fieldName);
        }

        if (changed) {
          part.setUpdatedAt(now);
        }
        updated.add(part.getId());
      }
    }

    for (String id : partIds) {
      if (!updated.contains(id)) {
        notFound.add(id);
      }
    }

    partStore.saveAll(parts);
    return new BatchResult(updated.size(), notFound);
  }

  public static class BatchResult {
    private int successCount;
    private List<String> failedIds;

    public BatchResult(int successCount, List<String> failedIds) {
      this.successCount = successCount;
      this.failedIds = failedIds;
    }

    public int getSuccessCount() {
      return successCount;
    }

    public void setSuccessCount(int successCount) {
      this.successCount = successCount;
    }

    public List<String> getFailedIds() {
      return failedIds;
    }

    public void setFailedIds(List<String> failedIds) {
      this.failedIds = failedIds;
    }
  }
}
