package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Order extends AbstractEntity<OrderId> implements AggregateRoot
{
  private List<OrderItem> items;
  private List<OrderPayment> payments;
  private OrderTotal totals;
  private OrderStateEnum orderState;
  private HashMap<String, Object> attributes;
  private Metadata metadata;

  public Order(OrderId id)
  {
    super(id);
    this.items = new ArrayList<>();
    this.payments = new ArrayList<>();
    this.totals = new OrderTotal();
    this.orderState = OrderStateEnum.BASKET;
    this.attributes = new HashMap<>();
    this.metadata = new Metadata().setEntityVersion(1);
  }

  public List<OrderItem> getItems()
  {
    return items;
  }

  public Order setItems(List<OrderItem> items)
  {
    this.items = items;
    return this;
  }

  public List<OrderPayment> getPayments()
  {
    return payments;
  }

  public Order setPayments(List<OrderPayment> payments)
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
