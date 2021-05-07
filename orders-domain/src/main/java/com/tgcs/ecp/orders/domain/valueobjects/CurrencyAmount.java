package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public final class CurrencyAmount
{
  private final Currency currency;
  private final BigDecimal amount;

  private CurrencyAmount(Builder builder)
  {
    currency = builder.currency;
    amount = builder.amount;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public Currency getCurrency()
  {
    return currency;
  }

  public BigDecimal getAmount()
  {
    return amount;
  }

  public static final class Builder
  {
    private Currency currency;
    private BigDecimal amount;

    private Builder()
    {
      this.currency = Currency.getInstance("EUR");
      this.amount = BigDecimal.ZERO;
    }

    public Builder currency(Currency currency)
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

    public Builder amount(BigDecimal amount)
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

    public CurrencyAmount build()
    {
      return new CurrencyAmount(this);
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
