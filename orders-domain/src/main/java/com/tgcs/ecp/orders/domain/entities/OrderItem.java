package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;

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
  private CurrencyAmount unitPrice;
  private BigDecimal quantity;
  private CurrencyAmount grossAmount;
  private CurrencyAmount netAmount;
  private List<Tax> taxes;
  private boolean voided;
  private Map<String, Object> attributes;

  private OrderItem(Builder builder)
  {
    super(builder.orderItemId);
    catalogItem = builder.catalogItem;
    unitPrice = builder.unitPrice;
    quantity = builder.quantity;
    grossAmount = builder.grossAmount;
    netAmount = builder.netAmount;
    taxes = builder.taxes;
    voided = builder.voided;
    attributes = builder.attributes;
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

  public CurrencyAmount getGrossAmount()
  {
    return grossAmount;
  }

  public CurrencyAmount getNetAmount()
  {
    return netAmount;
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

  public static final class Builder
  {
    private OrderItemId orderItemId;
    private CatalogItem catalogItem;
    private CurrencyAmount unitPrice;
    private BigDecimal quantity;
    private CurrencyAmount grossAmount;
    private CurrencyAmount netAmount;
    private List<Tax> taxes;
    private boolean voided;
    private Map<String, Object> attributes;

    private Builder()
    {
      this.orderItemId = null;
      this.catalogItem = CatalogItem.newBuilder().build();
      this.unitPrice = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      // Shouldn't we init this with ONE?
      this.quantity = BigDecimal.ZERO;
      this.grossAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.netAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.taxes = new ArrayList<>();
      this.voided = false;
      this.attributes = new HashMap<>();
    }

    public Builder orderItemId(OrderItemId orderItemId)
    {
      this.orderItemId = Objects.requireNonNull(orderItemId);
      return this;
    }

    public Builder catalogItem(CatalogItem catalogItem)
    {
      this.catalogItem = Objects.requireNonNull(catalogItem);
      return this;
    }

    public Builder unitPrice(CurrencyAmount unitPrice)
    {
      this.unitPrice = Objects.requireNonNull(unitPrice);
      updateTotals();

      return this;
    }

    public Builder quantity(BigDecimal quantity)
    {
      this.quantity = Objects.requireNonNull(quantity);
      updateTotals();

      return this;
    }

    public Builder taxes(List<Tax> taxes)
    {
      this.taxes = Objects.requireNonNull(taxes);
      updateTotals();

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

    public OrderItem build()
    {
      return new OrderItem(this);
    }

    protected void updateTotals()
    {
      // TODO: The amounts needs to take taxes into account (see Story B-62114)
      BigDecimal netAmount = this.quantity.multiply(this.unitPrice.getAmount());
      BigDecimal grossAmount = netAmount;

      this.netAmount = new CurrencyAmount(Currency.getInstance("EUR"), netAmount);
      this.grossAmount = new CurrencyAmount(Currency.getInstance("EUR"), grossAmount);
    }
  }
}
