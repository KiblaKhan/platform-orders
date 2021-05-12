package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public final class CurrencyAmount
{
  private final Currency currency;
  private final BigDecimal amount;

  public CurrencyAmount(Currency currency, BigDecimal amount)
  {
    this.currency = Objects.requireNonNull(currency);
    this.amount = Objects.requireNonNull(amount);
  }

  public Currency getCurrency()
  {
    return currency;
  }

  public BigDecimal getAmount()
  {
    return amount;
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
