package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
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

  public OrderItem(OrderItemId id)
  {
    super(id);
    this.catalogItem = CatalogItem.newBuilder().build();
    this.unitPrice = CurrencyAmount.newBuilder().build();
    this.quantity = BigDecimal.ZERO;
    this.grossAmount = CurrencyAmount.newBuilder().build();
    this.netAmount = CurrencyAmount.newBuilder().build();
    this.taxes = new ArrayList<>();
    this.voided = false;
    this.attributes = new HashMap<>();
  }

  public CatalogItem getItem()
  {
    return catalogItem;
  }

  public OrderItem setItem(CatalogItem catalogItem)
  {
    if (Objects.isNull(catalogItem))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.catalogItem = catalogItem;
      return this;
    }
  }

  public CurrencyAmount getUnitPrice()
  {
    return unitPrice;
  }

  public OrderItem setUnitPrice(CurrencyAmount unitPrice)
  {
    if (Objects.isNull(unitPrice))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.unitPrice = unitPrice;
      return this;
    }
  }

  public BigDecimal getQuantity()
  {
    return quantity;
  }

  public OrderItem setQuantity(BigDecimal quantity)
  {
    if (Objects.isNull(quantity))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.quantity = quantity;
      return this;
    }
  }

  public CurrencyAmount getGrossAmount()
  {
    return grossAmount;
  }

  public OrderItem setGrossAmount(CurrencyAmount grossAmount)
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

  public OrderItem setNetAmount(CurrencyAmount netAmount)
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

  public List<Tax> getTaxes()
  {
    return Collections.unmodifiableList(taxes);
  }

  public OrderItem setTaxes(List<Tax> taxes)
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

  public boolean isVoided()
  {
    return voided;
  }

  public OrderItem setVoided(boolean voided)
  {
    this.voided = voided;
    return this;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public OrderItem setAttributes(Map<String, Object> attributes)
  {
    if (Objects.isNull(attributes))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.attributes = attributes;
      return this;
    }
  }
}
