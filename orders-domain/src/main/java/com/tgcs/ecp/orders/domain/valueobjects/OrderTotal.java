package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

public final class OrderTotal
{
  private final CurrencyAmount discountAmount;
  private final CurrencyAmount amountWithoutTax;
  private final CurrencyAmount amount;
  private final CurrencyAmount paidAmount;
  private final CurrencyAmount changeDue;
  private final int itemCount;
  private final List<Tax> taxes;

  private OrderTotal(Builder builder)
  {
    discountAmount = builder.discountAmount;
    amountWithoutTax = builder.amountWithoutTax;
    amount = builder.amount;
    itemCount = builder.itemCount;
    paidAmount = builder.paidAmount;
    changeDue = builder.changeDue;
    taxes = builder.taxes;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public Builder newBuilderFromInstance()
  {
    return new Builder(this);
  }

  public CurrencyAmount getDiscountAmount()
  {
    return discountAmount;
  }

  public CurrencyAmount getAmountWithoutTax()
  {
    return amountWithoutTax;
  }

  public CurrencyAmount getAmount()
  {
    return amount;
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
        Objects.equals(this.amount, totals.amount) &&
        Objects.equals(this.amountWithoutTax, totals.amountWithoutTax) &&
        Objects.equals(this.paidAmount, totals.paidAmount) &&
        Objects.equals(this.changeDue, totals.changeDue) &&
        Objects.equals(this.itemCount, totals.itemCount) &&
        Objects.equals(this.taxes, totals.taxes);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(discountAmount, amount, amountWithoutTax, paidAmount, changeDue, itemCount, taxes);
  }

  public static final class Builder
  {
    private CurrencyAmount discountAmount;
    private CurrencyAmount amountWithoutTax;
    private CurrencyAmount paidAmount;
    private CurrencyAmount amount;
    private CurrencyAmount changeDue;
    private int itemCount;
    private List<Tax> taxes;

    private Builder()
    {
      this.discountAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.amountWithoutTax = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.amount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.paidAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.changeDue = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.itemCount = 0;
      this.taxes = new ArrayList<>();
    }

    private Builder(OrderTotal oldTotals)
    {
      this.discountAmount = oldTotals.getDiscountAmount();
      this.amountWithoutTax = oldTotals.getAmountWithoutTax();
      this.amount = oldTotals.getAmount();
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

    public Builder amountWithoutTax(CurrencyAmount amountWithoutTax)
    {
      this.amountWithoutTax = Objects.requireNonNull(amountWithoutTax);
      return this;
    }

    public Builder amount(CurrencyAmount amount)
    {
      this.amount = Objects.requireNonNull(amount);
      this.changeDue = new CurrencyAmount(Currency.getInstance("EUR"), this.paidAmount.getAmount().subtract(this.amount.getAmount()));
      return this;
    }

    public Builder paidAmount(CurrencyAmount paidAmount)
    {
      this.paidAmount = Objects.requireNonNull(paidAmount);
      this.changeDue = new CurrencyAmount(Currency.getInstance("EUR"), this.paidAmount.getAmount().subtract(this.amount.getAmount()));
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
