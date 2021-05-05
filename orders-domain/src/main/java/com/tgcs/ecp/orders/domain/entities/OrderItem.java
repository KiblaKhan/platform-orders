package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class OrderItem extends AbstractEntity<OrderItemId>
{
  private CatalogItem catalogItem;
  private CurrencyAmount unitPrice;
  private BigDecimal quantity;
  private CurrencyAmount grossAmount;
  private CurrencyAmount netAmount;
  private List<Tax> taxes;
  private boolean voided;
  private HashMap<String, Object> attributes;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

  public OrderItem(OrderItemId id)
  {
    super(id);
    this.catalogItem = new CatalogItem();
    this.unitPrice = new CurrencyAmount();
    this.quantity = BigDecimal.ZERO;
    this.grossAmount = new CurrencyAmount();
    this.netAmount = new CurrencyAmount();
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
    if (catalogItem != null)
    {
      this.catalogItem = catalogItem;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public CurrencyAmount getUnitPrice()
  {
    return unitPrice;
  }

  public OrderItem setUnitPrice(CurrencyAmount unitPrice)
  {
    if (unitPrice != null)
    {
      this.unitPrice = unitPrice;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public BigDecimal getQuantity()
  {
    return quantity;
  }

  public OrderItem setQuantity(BigDecimal quantity)
  {
    if (quantity != null)
    {
      this.quantity = quantity;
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

  public OrderItem setGrossAmount(CurrencyAmount grossAmount)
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

  public OrderItem setNetAmount(CurrencyAmount netAmount)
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

  public List<Tax> getTaxes()
  {
    return taxes;
  }

  public OrderItem setTaxes(List<Tax> taxes)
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

  public boolean isVoided()
  {
    return voided;
  }

  public OrderItem setVoided(boolean voided)
  {
    this.voided = voided;
    return this;
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public OrderItem setAttributes(HashMap<String, Object> attributes)
  {
    if (attributes != null)
    {
      this.attributes = attributes;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }
}
