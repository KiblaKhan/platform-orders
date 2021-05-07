package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class OrderTotal
{
  private CurrencyAmount discountAmount;
  private CurrencyAmount grossAmount;
  private CurrencyAmount netAmount;
  private int itemCount;
  private List<Tax> taxes;

  public OrderTotal()
  {
    this.discountAmount = new CurrencyAmount();
    this.grossAmount = new CurrencyAmount();
    this.netAmount = new CurrencyAmount();
    this.itemCount = 0;
    this.taxes = new ArrayList<>();
  }

  public CurrencyAmount getDiscountAmount()
  {
    return discountAmount;
  }

  public OrderTotal setDiscountAmount(CurrencyAmount discountAmount)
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

  public CurrencyAmount getGrossAmount()
  {
    return grossAmount;
  }

  public OrderTotal setGrossAmount(CurrencyAmount grossAmount)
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

  public CurrencyAmount getNetAmount()
  {
    return netAmount;
  }

  public OrderTotal setNetAmount(CurrencyAmount netAmount)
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

  public int getItemCount()
  {
    return itemCount;
  }

  public OrderTotal setItemCount(int itemCount)
  {
    this.itemCount = itemCount;
    return this;
  }

  public List<Tax> getTaxes()
  {
    return taxes;
  }

  public OrderTotal setTaxes(List<Tax> taxes)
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

}
