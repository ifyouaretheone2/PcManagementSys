package com.wodima.parts.model;

public enum TransactionType {
  IN("入库"),
  OUT("出库"),
  RETURN("退货"),
  DAMAGED("报损");

  private final String displayName;

  TransactionType(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  public static TransactionType fromString(String value) {
    if (value == null) return null;
    for (TransactionType type : values()) {
      if (type.name().equalsIgnoreCase(value) || type.displayName.equals(value)) {
        return type;
      }
    }
    return null;
  }
}
