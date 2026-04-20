package com.wodima.parts.web;

import com.wodima.parts.service.BatchOperationService;
import com.wodima.parts.service.BatchOperationService.BatchResult;
import com.wodima.parts.web.dto.BatchAdjustStockRequest;
import com.wodima.parts.web.dto.BatchDeleteRequest;
import com.wodima.parts.web.dto.BatchUpdateFieldRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/batch")
@CrossOrigin(origins = "*")
public class BatchOperationController {
  private final BatchOperationService service;

  public BatchOperationController(BatchOperationService service) {
    this.service = service;
  }

  @PostMapping("/delete")
  public BatchResult batchDelete(@Valid @RequestBody BatchDeleteRequest req) {
    return service.batchDelete(req.getIds());
  }

  @PostMapping("/adjust-stock")
  public BatchResult batchAdjustStock(@Valid @RequestBody BatchAdjustStockRequest req) {
    return service.batchAdjustStock(req.getPartIds(), req.getStock(), req.getOperator(), req.getRemark());
  }

  @PostMapping("/update-field")
  public BatchResult batchUpdateField(@Valid @RequestBody BatchUpdateFieldRequest req) {
    return service.batchUpdateField(req.getPartIds(), req.getFieldName(), req.getValue(), req.getOperator(), req.getRemark());
  }
}
