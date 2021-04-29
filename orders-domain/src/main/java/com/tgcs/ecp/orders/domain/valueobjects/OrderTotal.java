package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderTotal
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
    this.discountAmount = discountAmount;
    return this;
  }

  public CurrencyAmount getGrossAmount()
  {
    return grossAmount;
  }

  public OrderTotal setGrossAmount(CurrencyAmount grossAmount)
  {
    this.grossAmount = grossAmount;
    return this;
  }

  public CurrencyAmount getNetAmount()
  {
    return netAmount;
  }

  public OrderTotal setNetAmount(CurrencyAmount netAmount)
  {
    this.netAmount = netAmount;
    return this;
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
    this.taxes = taxes;
    return this;
  }
}
