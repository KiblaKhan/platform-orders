package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;

public class CurrencyAmount
{
  private BigDecimal amount;

  public CurrencyAmount()
  {
    this.amount = BigDecimal.ZERO;
  }


  public BigDecimal getAmount()
  {
    return amount;
  }

  public CurrencyAmount setAmount(BigDecimal amount)
  {
    this.amount = amount;
    return this;
  }
}
