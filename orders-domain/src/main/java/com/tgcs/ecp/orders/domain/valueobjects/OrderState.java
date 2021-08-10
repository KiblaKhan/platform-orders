package com.tgcs.ecp.orders.domain.valueobjects;

public enum OrderState
{
  BASKET("BASKET"),

  CHECKOUT("CHECKOUT"),

  ACCEPTED("ACCEPTED"),

  EXPIRED("EXPIRED"),

  CANCELLED("CANCELLED"),

  COMPLETED("COMPLETED");

  private String value;

  OrderState(String value)
  {
    this.value = value;
  }

  public String getValue()
  {
    return this.value;
  }
}
