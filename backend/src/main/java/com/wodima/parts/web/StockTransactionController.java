package com.wodima.parts.web;

import com.wodima.parts.model.StockTransaction;
import com.wodima.parts.model.TransactionType;
import com.wodima.parts.service.StockTransactionService;
import com.wodima.parts.web.dto.StockTransactionCreateRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class StockTransactionController {
  private final StockTransactionService service;

  public StockTransactionController(StockTransactionService service) {
    this.service = service;
  }

  @GetMapping
  public List<StockTransaction> list(
      @RequestParam(name = "partId", required = false) String partId,
      @RequestParam(name = "partName", required = false) String partName,
      @RequestParam(name = "type", required = false) String type,
      @RequestParam(name = "operator", required = false) String operator,
      @RequestParam(name = "startDate", required = false) String startDate,
      @RequestParam(name = "endDate", required = false) String endDate) {
    TransactionType transactionType = type == null ? null : TransactionType.fromString(type);
    return service.list(partId, partName, transactionType, operator, startDate, endDate);
  }

  @PostMapping
  public StockTransaction create(@Valid @RequestBody StockTransactionCreateRequest req) {
    return service.createTransaction(
        req.getPartId(),
        req.getType(),
        req.getQuantity(),
        req.getReason(),
        req.getOperator(),
        req.getRemark());
  }
}
