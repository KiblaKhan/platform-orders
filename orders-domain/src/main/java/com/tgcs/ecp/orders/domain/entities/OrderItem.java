package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueObjects.Item;
import com.tgcs.ecp.orders.domain.valueObjects.Tax;

import java.math.BigDecimal;
import java.util.HashMap;

public class OrderItem extends AbstractEntity<OrderItemId> implements AggregateRoot
{
  private OrderItemId orderItemId;
  private Item catalogItem;
  private BigDecimal unitPrice;
  private BigDecimal quantity;
  private BigDecimal grossAmount;
  private BigDecimal netAmount;
  private Tax[] taxes;
  private boolean voided;
  private HashMap<String, Object> attributes;

  protected OrderItem(OrderItemId identifier)
  {
    super(identifier);
  }


  public OrderItemId getOrderItemId()
  {
    return orderItemId;
  }

  public OrderItem setOrderItemId(OrderItemId orderItemId)
  {
    this.orderItemId = orderItemId;
    return this;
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

  public Tax[] getTaxes()
  {
    return taxes;
  }

  public OrderItem setTaxes(Tax[] taxes)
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
