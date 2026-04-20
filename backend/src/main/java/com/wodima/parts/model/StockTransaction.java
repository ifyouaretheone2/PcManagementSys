package com.wodima.parts.model;

import java.math.BigDecimal;

public class StockTransaction {
  private String id;
  private String partId;
  private String partName;
  private String partCategory;
  private String partBrand;
  private String partModel;
  private BigDecimal partPrice;
  private TransactionType type;
  private Integer quantity;
  private Integer balanceBefore;
  private Integer balanceAfter;
  private String reason;
  private String operator;
  private String location;
  private String remark;
  private String createdAt;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getPartId() {
    return partId;
  }

  public void setPartId(String partId) {
    this.partId = partId;
  }

  public String getPartName() {
    return partName;
  }

  public void setPartName(String partName) {
    this.partName = partName;
  }

  public String getPartCategory() {
    return partCategory;
  }

  public void setPartCategory(String partCategory) {
    this.partCategory = partCategory;
  }

  public String getPartBrand() {
    return partBrand;
  }

  public void setPartBrand(String partBrand) {
    this.partBrand = partBrand;
  }

  public String getPartModel() {
    return partModel;
  }

  public void setPartModel(String partModel) {
    this.partModel = partModel;
  }

  public BigDecimal getPartPrice() {
    return partPrice;
  }

  public void setPartPrice(BigDecimal partPrice) {
    this.partPrice = partPrice;
  }

  public TransactionType getType() {
    return type;
  }

  public void setType(TransactionType type) {
    this.type = type;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public Integer getBalanceBefore() {
    return balanceBefore;
  }

  public void setBalanceBefore(Integer balanceBefore) {
    this.balanceBefore = balanceBefore;
  }

  public Integer getBalanceAfter() {
    return balanceAfter;
  }

  public void setBalanceAfter(Integer balanceAfter) {
    this.balanceAfter = balanceAfter;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }

  public String getOperator() {
    return operator;
  }

  public void setOperator(String operator) {
    this.operator = operator;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }
}
