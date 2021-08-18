package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethod;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;
import com.tgcs.ecp.orders.text.OrdersText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class OrderItem extends AbstractEntity<OrderItemId>
{
  private CatalogItem catalogItem;
  private OrderItemId parentOrderItemId;
  private CurrencyAmount unitPrice;
  private BigDecimal quantity;
  private CurrencyAmount amountWithoutTax;
  private CurrencyAmount amount;
  private List<Tax> taxes;
  private boolean voided;
  private Map<String, Object> attributes;
  private String entryData;
  private EntryMethod entryMethod;
  private Currency currency;

  private OrderItem(Builder builder)
  {
    super(builder.orderItemId);
    parentOrderItemId = builder.parentOrderItemId;
    catalogItem = Objects.requireNonNull(builder.catalogItem);
    unitPrice = builder.unitPrice;
    quantity = builder.quantity;
    amountWithoutTax = builder.amountWithoutTax;
    amount = builder.amount;
    taxes = builder.taxes;
    voided = builder.voided;
    attributes = builder.attributes;
    entryData = builder.entryData;
    entryMethod = builder.entryMethod;
    currency = Objects.requireNonNull(builder.currency);

    updateTotals();
  }

  public void voidItem()
  {
    if (this.isVoided())
    {
      throw new EcpException(OrdersText.orderVoidItemAlreadyVoided());
    }

    this.voided = true;
  }

  public void setParentOrderItemId(OrderItemId parentOrderItemId)
  {
    this.parentOrderItemId = parentOrderItemId;
  }

  public void setQuantity(BigDecimal quantity)
  {
    Objects.requireNonNull(quantity);

    if (isVoided())
    {
      throw new EcpException(OrdersText.orderChangeItemAlreadyVoided());
    }

    if (!catalogItem.isQuantityChangeAllowed())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed());
    }

    if (quantity.compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero());
    }

    this.quantity = quantity;

    updateTotals();
  }

  public void setUnitPrice(CurrencyAmount unitPrice)
  {
    this.unitPrice = unitPrice;

    updateTotals();
  }

  public void setAmountWithoutTax(CurrencyAmount amountWithoutTax)
  {
    this.amountWithoutTax = amountWithoutTax;

    updateTotals();
  }

  public void setAmount(CurrencyAmount amount)
  {
    this.amount = amount;

    updateTotals();
  }

  public void setTaxes(List<Tax> taxes)
  {
    this.taxes = taxes;

    updateTotals();
  }

  public void setEntryData(String entryData)
  {
    this.entryData = entryData;
  }

  public void setEntryMethod(EntryMethod entryMethod)
  {
    this.entryMethod = entryMethod;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public CatalogItem getItem()
  {
    return catalogItem;
  }

  public CurrencyAmount getUnitPrice()
  {
    return unitPrice;
  }

  public BigDecimal getQuantity()
  {
    return quantity;
  }

  public CurrencyAmount getAmountWithoutTax()
  {
    return amountWithoutTax;
  }

  public CurrencyAmount getAmount()
  {
    return amount;
  }

  public List<Tax> getTaxes()
  {
    return Collections.unmodifiableList(taxes);
  }

  public boolean isVoided()
  {
    return voided;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public String getEntryData()
  {
    return entryData;
  }

  public EntryMethod getEntryMethod()
  {
    return entryMethod;
  }

  public OrderItemId getParentOrderItemId()
  {
    return parentOrderItemId;
  }

  public boolean isChildItem()
  {
    return this.parentOrderItemId != null;
  }
  
  public Currency getCurrency()
  {
    return currency;
  }

  public static final class Builder
  {
    private OrderItemId orderItemId;
    private CatalogItem catalogItem;
    private OrderItemId parentOrderItemId;
    private CurrencyAmount unitPrice;
    private BigDecimal quantity;
    private CurrencyAmount amountWithoutTax;
    private CurrencyAmount amount;
    private List<Tax> taxes;
    private boolean voided;
    private Map<String, Object> attributes;
    private String entryData;
    private EntryMethod entryMethod;
    private Currency currency;

    private Builder()
    {
      this.orderItemId = null;
      this.catalogItem = null;
      this.parentOrderItemId = null;
      this.unitPrice = null;
      this.quantity = BigDecimal.ZERO;
      this.amountWithoutTax = null;
      this.amount = null;
      this.taxes = new ArrayList<>();
      this.voided = false;
      this.attributes = new HashMap<>();
      this.entryData = null;
      this.entryMethod = EntryMethod.SCANNED;
      this.currency = null;
    }

    public Builder orderItemId(String orderItemId)
    {
      this.orderItemId = new OrderItemId(Objects.requireNonNull(orderItemId));
      return this;
    }

    public Builder catalogItem(CatalogItem catalogItem)
    {
      this.catalogItem = Objects.requireNonNull(catalogItem);
      return this;
    }

    public Builder parentOrderItemId(String parentOrderItemId)
    {
      this.parentOrderItemId = parentOrderItemId == null ? null : new OrderItemId(parentOrderItemId);
      return this;
    }

    public Builder unitPrice(CurrencyAmount unitPrice)
    {
      if (unitPrice == null)
      {
        this.unitPrice = null;
      }
      else
      {
        this.unitPrice = this.catalogItem.isNegativePrice() ? unitPrice.toNegativeAmount() : unitPrice;
      }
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

    public Builder quantity(BigDecimal quantity)
    {
      this.quantity = Objects.requireNonNull(quantity);
      return this;
    }

    public Builder taxes(List<Tax> taxes)
    {
      this.taxes = Objects.requireNonNull(taxes);
      return this;
    }

    public Builder voided(boolean voided)
    {
      this.voided = voided;
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      this.attributes = Objects.requireNonNull(attributes);
      return this;
    }

    public Builder entryData(String entryData)
    {
      this.entryData = entryData;
      return this;
    }

    public Builder entryMethod(EntryMethod entryMethod)
    {
      this.entryMethod = Objects.requireNonNull(entryMethod);
      return this;
    }

    public Builder currency(Currency currency)
    {
      this.currency = Objects.requireNonNull(currency);
      return this;
    }

    public OrderItem build()
    {
      return new OrderItem(this);
    }
  }

  protected void updateTotals()
  {
    //TODO: The amounts needs to take taxes into account (see Story B-62114)
    BigDecimal amount = this.quantity.multiply(this.unitPrice != null ? this.unitPrice.getAmount() : BigDecimal.ZERO);
    BigDecimal amountWithoutTax = amount;

    this.amount = new CurrencyAmount(currency, amount);
    this.amountWithoutTax = new CurrencyAmount(currency, amountWithoutTax);
  }
}
