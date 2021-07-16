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
  private final Currency currency;

  private OrderTotal(Builder builder)
  {
    currency = builder.currency;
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

  public Currency getCurrency()
  {
    return currency;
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
        Objects.equals(this.taxes, totals.taxes) &&
        Objects.equals(this.currency, totals.currency);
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
    private Currency currency;

    private Builder()
    {
      this.discountAmount = null;
      this.amountWithoutTax = null;
      this.amount = null;
      this.paidAmount = null;
      this.changeDue = null;
      this.itemCount = 0;
      this.taxes = new ArrayList<>();
      this.currency = null;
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
      this.currency = oldTotals.getCurrency();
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
      return this;
    }

    public Builder paidAmount(CurrencyAmount paidAmount)
    {
      this.paidAmount = Objects.requireNonNull(paidAmount);
      return this;
    }

    private void updateChangeDue()
    {
      Objects.requireNonNull(this.paidAmount);
      Objects.requireNonNull(this.amount);
      this.changeDue = this.paidAmount.subtract(this.amount);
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

    public Builder currency(Currency currency)
    {
      this.currency = Objects.requireNonNull(currency);
      return this;
    }

    public OrderTotal build()
    {
      Objects.requireNonNull(this.currency);

      this.amount = new CurrencyAmount(this.currency, this.amount == null ? BigDecimal.ZERO : this.amount.getAmount());
      this.paidAmount = new CurrencyAmount(this.currency, this.paidAmount == null ? BigDecimal.ZERO : this.paidAmount.getAmount());
      this.changeDue = new CurrencyAmount(this.currency, this.changeDue == null ? BigDecimal.ZERO : this.changeDue.getAmount());
      this.discountAmount = new CurrencyAmount(this.currency, this.discountAmount == null ? BigDecimal.ZERO : this.discountAmount.getAmount());
      this.amountWithoutTax = new CurrencyAmount(this.currency, this.amountWithoutTax == null ? BigDecimal.ZERO : this.amountWithoutTax.getAmount());

      updateChangeDue();

      return new OrderTotal(this);
    }
  }
}
