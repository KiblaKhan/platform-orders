package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public class CurrencyAmount
{
  private Currency currency;
  private BigDecimal amount;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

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
    if (amount != null)
    {
      this.amount = amount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public Currency getCurrency()
  {
    return currency;
  }

  public CurrencyAmount setCurrency(Currency currency)
  {
    if (currency != null)
    {
      this.currency = currency;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  @Override
  public boolean equals(Object o)
  {
    if (this == o)
    {
      return true;
    }
    if (o == null || getClass() != o.getClass())
    {
      return false;
    }
    CurrencyAmount currency = (CurrencyAmount) o;

    return Objects.equals(this.currency, currency.currency) &&
           Objects.equals(this.amount, currency.amount);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(currency, amount);
  }

}
