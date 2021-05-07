package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OrderTotal
{
  private final CurrencyAmount discountAmount;
  private final CurrencyAmount grossAmount;
  private final CurrencyAmount netAmount;
  private final int itemCount;
  private final List<Tax> taxes;

  private OrderTotal(Builder builder)
  {
    discountAmount = builder.discountAmount;
    grossAmount = builder.grossAmount;
    netAmount = builder.netAmount;
    itemCount = builder.itemCount;
    taxes = builder.taxes;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public CurrencyAmount getDiscountAmount()
  {
    return discountAmount;
  }

  public CurrencyAmount getGrossAmount()
  {
    return grossAmount;
  }

  public CurrencyAmount getNetAmount()
  {
    return netAmount;
  }

  public int getItemCount()
  {
    return itemCount;
  }

  public List<Tax> getTaxes()
  {
    return Collections.unmodifiableList(taxes);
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
    OrderTotal totals = (OrderTotal) o;

    return Objects.equals(this.discountAmount, totals.discountAmount) &&
        Objects.equals(this.netAmount, totals.netAmount) &&
        Objects.equals(this.grossAmount, totals.grossAmount) &&
        Objects.equals(this.itemCount, totals.itemCount) &&
        Objects.equals(this.taxes, totals.taxes);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(discountAmount, netAmount, grossAmount, itemCount, taxes);
  }

  public static final class Builder
  {
    private CurrencyAmount discountAmount;
    private CurrencyAmount grossAmount;
    private CurrencyAmount netAmount;
    private int itemCount;
    private List<Tax> taxes;

    private Builder()
    {
      this.discountAmount = CurrencyAmount.newBuilder().build();
      this.grossAmount = CurrencyAmount.newBuilder().build();
      this.netAmount = CurrencyAmount.newBuilder().build();
      this.itemCount = 0;
      this.taxes = new ArrayList<>();
    }

    public Builder discountAmount(CurrencyAmount discountAmount)
    {
      if (Objects.isNull(discountAmount))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.discountAmount = discountAmount;
        return this;
      }
    }

    public Builder grossAmount(CurrencyAmount grossAmount)
    {
      if (Objects.isNull(grossAmount))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.grossAmount = grossAmount;
        return this;
      }
    }

    public Builder netAmount(CurrencyAmount netAmount)
    {
      if (Objects.isNull(netAmount))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.netAmount = netAmount;
        return this;
      }
    }

    public Builder itemCount(int itemCount)
    {
      this.itemCount = itemCount;
      return this;
    }

    public Builder taxes(List<Tax> taxes)
    {
      if (Objects.isNull(taxes))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.taxes = taxes;
        return this;
      }
    }

    public OrderTotal build()
    {
      return new OrderTotal(this);
    }
  }


}
