package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.Currency;

public class CurrencyAmount
{
  private Currency currency;
  private BigDecimal amount;

  public CurrencyAmount()
  {
    this.amount = BigDecimal.ZERO;
    // todo how to handle Currency properly? For the time being I'll set a country code that returns EURO
    this.currency = Currency.getInstance("EUR");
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

  public Currency getCurrency()
  {
    return currency;
  }

  public CurrencyAmount setCurrency(Currency currency)
  {
    this.currency = currency;
    return this;
  }
}
