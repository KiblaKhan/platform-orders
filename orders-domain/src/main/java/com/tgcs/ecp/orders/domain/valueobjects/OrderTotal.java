package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrderTotal
{
  private CurrencyAmount discountAmount;
  private CurrencyAmount grossAmount;
  private CurrencyAmount netAmount;
  private int itemCount;
  private List<Tax> taxes;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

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
    if (discountAmount != null)
    {
      this.discountAmount = discountAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public CurrencyAmount getGrossAmount()
  {
    return grossAmount;
  }

  public OrderTotal setGrossAmount(CurrencyAmount grossAmount)
  {
    if (grossAmount != null)
    {
      this.grossAmount = grossAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public CurrencyAmount getNetAmount()
  {
    return netAmount;
  }

  public OrderTotal setNetAmount(CurrencyAmount netAmount)
  {
    if (netAmount != null)
    {
      this.netAmount = netAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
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
    if (taxes != null)
    {
      this.taxes = taxes;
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
