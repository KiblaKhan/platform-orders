package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.Item;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

public class OrderItem extends AbstractEntity<OrderItemId>
{
  private Item catalogItem;
  private BigDecimal unitPrice;
  private BigDecimal quantity;
  private BigDecimal grossAmount;
  private BigDecimal netAmount;
  private List<Tax> taxes;
  private boolean voided;
  private HashMap<String, Object> attributes;

  protected OrderItem(OrderItemId identifier)
  {
    super(identifier);
    this.unitPrice = BigDecimal.ZERO;
    this.quantity = BigDecimal.ZERO;
    this.grossAmount = BigDecimal.ZERO;
    this.netAmount = BigDecimal.ZERO;
    this.taxes = null;
    this.voided = false;
    this.attributes = new HashMap<>();
  }

  public Item getCatalogItem()
  {
    return catalogItem;
  }

  public OrderItem setCatalogItem(Item catalogItem)
  {
    this.catalogItem = catalogItem;
    return this;
  }

  public BigDecimal getUnitPrice()
  {
    return unitPrice;
  }

  public OrderItem setUnitPrice(BigDecimal unitPrice)
  {
    this.unitPrice = unitPrice;
    return this;
  }

  public BigDecimal getQuantity()
  {
    return quantity;
  }

  public OrderItem setQuantity(BigDecimal quantity)
  {
    this.quantity = quantity;
    return this;
  }

  public BigDecimal getGrossAmount()
  {
    return grossAmount;
  }

  public OrderItem setGrossAmount(BigDecimal grossAmount)
  {
    this.grossAmount = grossAmount;
    return this;
  }

  public BigDecimal getNetAmount()
  {
    return netAmount;
  }

  public OrderItem setNetAmount(BigDecimal netAmount)
  {
    this.netAmount = netAmount;
    return this;
  }

  public List<Tax> getTaxes()
  {
    return taxes;
  }

  public OrderItem setTaxes(List<Tax> taxes)
  {
    this.taxes = taxes;
    return this;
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
    this.attributes = attributes;
    return this;
  }
}
