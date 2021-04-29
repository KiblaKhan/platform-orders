package com.tgcs.ecp.orders.domain.rootAggregate;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.valueObjects.Metadata;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.valueObjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueObjects.OrderTotal;

import java.util.HashMap;

public class Order extends AbstractEntity<OrderId> implements AggregateRoot
{
  private OrderId orderId;
  private OrderItem[] items;
  private OrderPayment[] payments;
  private OrderTotal totals;
  private OrderStateEnum orderState;
  private HashMap<String, Object> attributes;
  private Metadata metadata;

  protected Order(OrderId id)
  {
    super(id);
  }

  public OrderId getOrderId()
  {
    return orderId;
  }

  public Order setOrderId(OrderId orderId)
  {
    this.orderId = orderId;
    return this;
  }

  public OrderItem[] getItems()
  {
    return items;
  }

  public Order setItems(OrderItem[] items)
  {
    this.items = items;
    return this;
  }

  public OrderPayment[] getPayments()
  {
    return payments;
  }

  public Order setPayments(OrderPayment[] payments)
  {
    this.payments = payments;
    return this;
  }

  public OrderTotal getTotals()
  {
    return totals;
  }

  public Order setTotals(OrderTotal totals)
  {
    this.totals = totals;
    return this;
  }

  public OrderStateEnum getOrderState()
  {
    return orderState;
  }

  public Order setOrderState(OrderStateEnum orderState)
  {
    this.orderState = orderState;
    return this;
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Order setAttributes(HashMap<String, Object> attributes)
  {
    this.attributes = attributes;
    return this;
  }

  public Metadata getMetadata()
  {
    return metadata;
  }

  public Order setMetadata(Metadata metadata)
  {
    this.metadata = metadata;
    return this;
  }
}
