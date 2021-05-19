package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

public final class OrderTotal
{
  private final CurrencyAmount discountAmount;
  private final CurrencyAmount grossAmount;
  private final CurrencyAmount netAmount;
  private final CurrencyAmount paidAmount;
  private final CurrencyAmount changeDue;
  private final int itemCount;
  private final List<Tax> taxes;

  private OrderTotal(Builder builder)
  {
    discountAmount = builder.discountAmount;
    grossAmount = builder.grossAmount;
    netAmount = builder.netAmount;
    itemCount = builder.itemCount;
    paidAmount = builder.paidAmount;
    changeDue = builder.changeDue;
    taxes = builder.taxes;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public static Builder newBuilderFromInstance(OrderTotal oldTotals)
  {
    return new Builder(oldTotals);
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

  public CurrencyAmount getPaidAmount()
  {
    return paidAmount;
  }

  public CurrencyAmount getChangeDue()
  {
    return changeDue;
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
        Objects.equals(this.paidAmount, totals.paidAmount) &&
        Objects.equals(this.changeDue, totals.changeDue) &&
        Objects.equals(this.itemCount, totals.itemCount) &&
        Objects.equals(this.taxes, totals.taxes);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(discountAmount, netAmount, grossAmount, paidAmount, changeDue, itemCount, taxes);
  }

  public static final class Builder
  {
    private CurrencyAmount discountAmount;
    private CurrencyAmount grossAmount;
    private CurrencyAmount paidAmount;
    private CurrencyAmount netAmount;
    private CurrencyAmount changeDue;
    private int itemCount;
    private List<Tax> taxes;

    private Builder()
    {
      this.discountAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.grossAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.netAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.paidAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.changeDue = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.itemCount = 0;
      this.taxes = new ArrayList<>();
    }

    private Builder(OrderTotal oldTotals)
    {
      this.discountAmount = oldTotals.getDiscountAmount();
      this.grossAmount = oldTotals.getGrossAmount();
      this.netAmount = oldTotals.getNetAmount();
      this.paidAmount = oldTotals.getPaidAmount();
      this.changeDue = oldTotals.getChangeDue();
      this.itemCount = oldTotals.getItemCount();
      this.taxes = oldTotals.getTaxes();
    }

    public Builder discountAmount(CurrencyAmount discountAmount)
    {
      this.discountAmount = Objects.requireNonNull(discountAmount);
      return this;
    }

    public Builder grossAmount(CurrencyAmount grossAmount)
    {
      this.grossAmount = Objects.requireNonNull(grossAmount);
      return this;
    }

    public Builder netAmount(CurrencyAmount netAmount)
    {
      this.netAmount = Objects.requireNonNull(netAmount);
      this.changeDue = new CurrencyAmount(Currency.getInstance("EUR"), this.paidAmount.getAmount().subtract(this.netAmount.getAmount()));
      return this;
    }

    public Builder paidAmount(CurrencyAmount paidAmount)
    {
      this.paidAmount = Objects.requireNonNull(paidAmount);
      this.changeDue = new CurrencyAmount(Currency.getInstance("EUR"), this.paidAmount.getAmount().subtract(this.netAmount.getAmount()));
      return this;
    }

    public Builder changeDue(CurrencyAmount changeDue)
    {
      this.changeDue = Objects.requireNonNull(changeDue);
      return this;
    }

    public Builder itemCount(int itemCount)
    {
      this.itemCount = itemCount;
      return this;
    }

    public Builder taxes(List<Tax> taxes)
    {
      this.taxes = Objects.requireNonNull(taxes);
      return this;
    }

    public OrderTotal build()
    {
      return new OrderTotal(this);
    }
  }


}
