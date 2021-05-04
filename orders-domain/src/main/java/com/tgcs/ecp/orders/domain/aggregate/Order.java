package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;

import java.math.BigDecimal;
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
    this.metadata = new Metadata();
  }

  public void addOrderItem(OrderItem orderItem)
  {
    if (orderItem == null)
    {
      throw new IllegalArgumentException("OrderItem can not be null");
    }

    // TODO: replace these RuntimeExceptions with actual domain exceptions later on.

    if (containsOrderItemId(orderItem.getId()))
    {
      throw new RuntimeException(String.format("OrderItem with id %s already exists in order %s", orderItem.getId(), getId()));
    }

    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Can not add OrderItem, Order is in state %s", orderState));
    }

    items.add(orderItem);

    updateMetadata();
    updateTotals();
  }

  protected boolean isOrderFinalized()
  {
    return orderState == OrderStateEnum.COMPLETED;
  }

  protected boolean containsOrderItemId(OrderItemId orderItemId)
  {
    return items.stream()
        .anyMatch(orderItem -> orderItem.getId().equals(orderItemId));
  }

  protected void updateMetadata()
  {
    this.metadata.setEntityVersion(this.metadata.getEntityVersion() + 1);
  }

  protected void updateTotals()
  {
    int itemCount = 0;
    BigDecimal netAmount = BigDecimal.ZERO;

    for (OrderItem orderItem : items)
    {
      // TODO: in the future take into account the UnitOfMeasure of the item.
      itemCount += orderItem.getQuantity().intValue();

      // TODO: take into account the currency of the unitPrice.
      netAmount = netAmount.add(orderItem.getQuantity().multiply(orderItem.getUnitPrice().getAmount()));
    }

    totals = new OrderTotal()
        .setItemCount(itemCount)
        .setNetAmount(new CurrencyAmount().setAmount(netAmount));
  }

  public List<OrderItem> getItems()
  {
    return items;
  }

  public Order setItems(List<OrderItem> items)
  {
    if (items == null)
    {
      items = new ArrayList<>();
    }
    this.items = items;
    return this;
  }

  public List<OrderPayment> getPayments()
  {
    return payments;
  }

  public Order setPayments(List<OrderPayment> payments)
  {
    if (payments == null)
    {
      payments = new ArrayList<>();
    }
    this.payments = payments;
    return this;
  }

  public OrderTotal getTotals()
  {
    return totals;
  }

  public Order setTotals(OrderTotal totals)
  {
    if (totals == null)
    {
      totals = new OrderTotal();
    }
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
    if (attributes == null)
    {
      attributes = new HashMap<>();
    }
    this.attributes = attributes;
    return this;
  }

  public Metadata getMetadata()
  {
    return metadata;
  }

  public Order setMetadata(Metadata metadata)
  {
    if (metadata == null)
    {
      metadata = new Metadata();
    }
    this.metadata = metadata;
    return this;
  }
}
