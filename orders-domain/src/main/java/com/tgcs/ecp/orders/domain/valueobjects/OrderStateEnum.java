package com.tgcs.ecp.orders.domain.valueobjects;

public enum OrderStateEnum
{
  BASKET("BASKET"),

  CHECKOUT("CHECKOUT"),

  SUBMITTED("SUBMITTED"),

  EXPIRED("EXPIRED"),

  CANCELLED("CANCELLED"),

  COMPLETED("COMPLETED");

  private String value;

  OrderStateEnum(String value)
  {
    this.value = value;
  }

  public String getValue()
  {
    return this.value;
  }
}
