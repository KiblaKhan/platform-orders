package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.List;

public class OrderTotal
{
  private BigDecimal discountAmount;
  private BigDecimal grossAmount;
  private BigDecimal netAmount;
  private int itemCount;
  private List<Tax> taxes;

  public BigDecimal getDiscountAmount()
  {
    return discountAmount;
  }

  public OrderTotal setDiscountAmount(BigDecimal discountAmount)
  {
    this.discountAmount = discountAmount;
    return this;
  }

  public BigDecimal getGrossAmount()
  {
    return grossAmount;
  }

  public OrderTotal setGrossAmount(BigDecimal grossAmount)
  {
    this.grossAmount = grossAmount;
    return this;
  }

  public BigDecimal getNetAmount()
  {
    return netAmount;
  }

  public OrderTotal setNetAmount(BigDecimal netAmount)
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
