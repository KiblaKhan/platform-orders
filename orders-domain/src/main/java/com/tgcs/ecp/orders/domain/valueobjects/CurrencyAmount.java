package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public final class CurrencyAmount
{
  private Currency currency;
  private BigDecimal amount;

  public CurrencyAmount(Currency currency, BigDecimal amount)
  {
    this.currency = currency;
    this.amount = amount;
  }

  public CurrencyAmount()
  {
    // todo how to handle Currency properly? For the time being I'll set a country code that returns EURO
    this(Currency.getInstance("EUR"), BigDecimal.ZERO);
  }

  public BigDecimal getAmount()
  {
    return amount;
  }

  public CurrencyAmount setAmount(BigDecimal amount)
  {
    if (Objects.isNull(amount))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.amount = amount;
      return this;
    }
  }

  public Currency getCurrency()
  {
    return currency;
  }

  public CurrencyAmount setCurrency(Currency currency)
  {
    if (Objects.isNull(currency))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.currency = currency;
      return this;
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
