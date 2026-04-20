package com.wodima.parts.service;

import com.wodima.parts.model.Part;
import com.wodima.parts.model.StockTransaction;
import com.wodima.parts.model.TransactionType;
import com.wodima.parts.storage.PartStore;
import com.wodima.parts.storage.TransactionStore;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class StockTransactionService {
  private final TransactionStore transactionStore;
  private final PartStore partStore;

  public StockTransactionService(TransactionStore transactionStore, PartStore partStore) {
    this.transactionStore = transactionStore;
    this.partStore = partStore;
  }

  public List<StockTransaction> list(
      String partId,
      String partName,
      TransactionType type,
      String operator,
      String startDate,
      String endDate) {
    List<StockTransaction> all = transactionStore.loadAll();
    List<StockTransaction> result = new ArrayList<>();

    for (StockTransaction t : all) {
      if (partId != null && !partId.isBlank() && !Objects.equals(partId, t.getPartId())) {
        continue;
      }
      if (partName != null && !partName.isBlank()) {
        String pn = t.getPartName() == null ? "" : t.getPartName().toLowerCase(Locale.ROOT);
        if (!pn.contains(partName.toLowerCase(Locale.ROOT))) {
          continue;
        }
      }
      if (type != null && type != t.getType()) {
        continue;
      }
      if (operator != null && !operator.isBlank()) {
        String op = t.getOperator() == null ? "" : t.getOperator().toLowerCase(Locale.ROOT);
        if (!op.contains(operator.toLowerCase(Locale.ROOT))) {
          continue;
        }
      }
      if (startDate != null && !startDate.isBlank() && t.getCreatedAt() != null) {
        if (t.getCreatedAt().compareTo(startDate) < 0) {
          continue;
        }
      }
      if (endDate != null && !endDate.isBlank() && t.getCreatedAt() != null) {
        if (t.getCreatedAt().compareTo(endDate + "T23:59:59") > 0) {
          continue;
        }
      }
      result.add(t);
    }

    result.sort(
        Comparator.comparing(
                StockTransaction::getCreatedAt, Comparator.nullsLast(String::compareTo))
            .reversed());
    return result;
  }

  public StockTransaction createTransaction(
      String partId,
      TransactionType type,
      int quantity,
      String reason,
      String operator,
      String remark) {
    List<Part> parts = partStore.loadAll();
    Part part = null;
    int partIndex = -1;

    for (int i = 0; i < parts.size(); i++) {
      if (Objects.equals(parts.get(i).getId(), partId)) {
        part = parts.get(i);
        partIndex = i;
        break;
      }
    }

    if (part == null) {
      throw new NotFoundException("未找到该配件: " + partId);
    }

    int balanceBefore = part.getStock() == null ? 0 : part.getStock();
    int balanceAfter;

    switch (type) {
      case IN:
        balanceAfter = balanceBefore + quantity;
        break;
      case OUT:
      case RETURN:
      case DAMAGED:
        if (balanceBefore < quantity) {
          throw new IllegalArgumentException("库存不足，当前库存: " + balanceBefore);
        }
        balanceAfter = balanceBefore - quantity;
        break;
      default:
        throw new IllegalArgumentException("不支持的交易类型: " + type);
    }

    part.setStock(balanceAfter);
    part.setUpdatedAt(Instant.now().toString());
    parts.set(partIndex, part);
    partStore.saveAll(parts);

    StockTransaction transaction = new StockTransaction();
    transaction.setId(UUID.randomUUID().toString());
    transaction.setPartId(part.getId());
    transaction.setPartName(part.getName());
    transaction.setPartCategory(part.getCategory());
    transaction.setPartBrand(part.getBrand());
    transaction.setPartModel(part.getModel());
    transaction.setPartPrice(part.getPrice());
    transaction.setType(type);
    transaction.setQuantity(quantity);
    transaction.setBalanceBefore(balanceBefore);
    transaction.setBalanceAfter(balanceAfter);
    transaction.setReason(trimToNull(reason));
    transaction.setOperator(trimToNull(operator));
    transaction.setLocation(part.getLocation());
    transaction.setRemark(trimToNull(remark));
    transaction.setCreatedAt(Instant.now().toString());

    List<StockTransaction> transactions = transactionStore.loadAll();
    transactions.add(transaction);
    transactionStore.saveAll(transactions);

    return transaction;
  }

  public StockTransaction createManualTransaction(
      String partId,
      String partName,
      String partCategory,
      TransactionType type,
      int quantity,
      int balanceBefore,
      int balanceAfter,
      String reason,
      String operator,
      String remark) {
    StockTransaction transaction = new StockTransaction();
    transaction.setId(UUID.randomUUID().toString());
    transaction.setPartId(partId);
    transaction.setPartName(partName);
    transaction.setPartCategory(partCategory);
    transaction.setType(type);
    transaction.setQuantity(quantity);
    transaction.setBalanceBefore(balanceBefore);
    transaction.setBalanceAfter(balanceAfter);
    transaction.setReason(trimToNull(reason));
    transaction.setOperator(trimToNull(operator));
    transaction.setRemark(trimToNull(remark));
    transaction.setCreatedAt(Instant.now().toString());

    List<StockTransaction> transactions = transactionStore.loadAll();
    transactions.add(transaction);
    transactionStore.saveAll(transactions);

    return transaction;
  }

  private static String trimToNull(String s) {
    if (s == null) return null;
    String t = s.trim();
    return t.isBlank() ? null : t;
  }
}
