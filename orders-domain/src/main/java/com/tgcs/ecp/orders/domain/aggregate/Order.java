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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Order extends AbstractEntity<OrderId> implements AggregateRoot
{
  private List<OrderItem> items;
  private List<OrderPayment> payments;
  private OrderTotal totals;
  private OrderStateEnum orderState;
  private Map<String, Object> attributes;
  private Metadata metadata;

  public Order(OrderId id)
  {
    super(id);
    this.items = new ArrayList<>();
    this.payments = new ArrayList<>();
    this.totals = OrderTotal.newBuilder().build();
    this.orderState = OrderStateEnum.BASKET;
    this.attributes = new HashMap<>();
    this.metadata = Metadata.newBuilder().build();
  }

  public void addOrderItem(OrderItem orderItem)
  {
    if (orderItem == null)
    {
      throw new IllegalArgumentException("OrderItem can not be null");
    }

    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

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
    this.metadata = Metadata.incrementVersion(metadata);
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

    totals = OrderTotal.newBuilder().itemCount(itemCount).netAmount(CurrencyAmount.newBuilder().amount(netAmount).build()).build();
  }

  public List<OrderItem> getItems()
  {
    return Collections.unmodifiableList(items);
  }

  public Order setItems(List<OrderItem> items)
  {
    if (items == null)
    {
      throw new RuntimeException("items can not be null");
    }
    this.items = items;
    return this;
  }

  public List<OrderPayment> getPayments()
  {
    return Collections.unmodifiableList(payments);
  }

  public Order setPayments(List<OrderPayment> payments)
  {
    if (payments == null)
    {
      throw new RuntimeException("payments can not be null");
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
      throw new RuntimeException("totals can not be null");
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
    if (orderState == null)
    {
      throw new RuntimeException("orderState can not be null");
    }

    this.orderState = orderState;
    return this;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public Order setAttributes(HashMap<String, Object> attributes)
  {
    if (attributes == null)
    {
      throw new RuntimeException("attributes can not be null");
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
      throw new RuntimeException("metadata can not be null");
    }
    this.metadata = metadata;
    return this;
  }
}
