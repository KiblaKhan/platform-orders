package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Order extends AbstractEntity<OrderId> implements AggregateRoot
{
  private List<OrderItem> items;
  private List<OrderPayment> payments;
  private OrderTotal totals;
  private OrderStateEnum orderState;
  private Map<String, Object> attributes;
  private Metadata metadata;

  private Order(Builder builder)
  {
    super(builder.orderId);
    this.items = builder.items;
    this.payments = builder.payments;
    this.totals = builder.totals;
    this.orderState = builder.orderState;
    this.attributes = builder.attributes;
    this.metadata = builder.metadata;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public List<OrderItem> getItems()
  {
    return Collections.unmodifiableList(items);
  }

  public List<OrderPayment> getPayments()
  {
    return Collections.unmodifiableList(payments);
  }

  public OrderTotal getTotals()
  {
    return totals;
  }

  public OrderStateEnum getOrderState()
  {
    return orderState;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public Metadata getMetadata()
  {
    return metadata;
  }

  public static final class Builder
  {
    private OrderId orderId;
    private List<OrderItem> items;
    private List<OrderPayment> payments;
    private OrderTotal totals;
    private OrderStateEnum orderState;
    private Map<String, Object> attributes;
    private Metadata metadata;

    private Builder()
    {
      this.orderId = null;
      this.items = new ArrayList<>();
      this.payments = new ArrayList<>();
      this.totals = OrderTotal.newBuilder().build();
      this.orderState = OrderStateEnum.BASKET;
      this.attributes = new HashMap<>();
      this.metadata = Metadata.newBuilder().build();
    }

    public Builder orderId(OrderId orderId)
    {
      this.orderId = Objects.requireNonNull(orderId);
      return this;
    }

    public Builder items(List<OrderItem> items)
    {
      this.items = Objects.requireNonNull(items);
      return this;
    }

    public Builder payments(List<OrderPayment> payments)
    {
      this.payments = Objects.requireNonNull(payments);
      return this;
    }

    public Builder totals(OrderTotal totals)
    {
      this.totals = Objects.requireNonNull(totals);
      return this;
    }

    public Builder orderState(OrderStateEnum orderState)
    {
      this.orderState = Objects.requireNonNull(orderState);
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      this.attributes = Objects.requireNonNull(attributes);
      return this;
    }

    public Builder metadata(Metadata metadata)
    {
      this.metadata = Objects.requireNonNull(metadata);
      return this;
    }

    public Order build()
    {
      return new Order(this);
    }
  }

  protected boolean isOrderFinalized()
  {
    return orderState == OrderStateEnum.COMPLETED;
  }

  private boolean isOrderPaid()
  {
    if (payments.size() == 0 && totals.getNetAmount().getAmount().compareTo(BigDecimal.ZERO) > 0)
    {
      return false;
    }
    else
    {
      BigDecimal amountPaid = payments.stream()
              .filter(p -> !p.isVoided())
              .map(OrderPayment::getAuthorizedAmount)
              .map(CurrencyAmount::getAmount)
              .reduce(BigDecimal.ZERO, BigDecimal::add);

      return amountPaid.compareTo(totals.getNetAmount().getAmount()) >= 0;
    }
  }

  public void addOrderItem(OrderItem orderItem)
  {
    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

    if (containsOrderItemId(Objects.requireNonNull(orderItem).getId()))
    {
      throw new RuntimeException(String.format("OrderItem with id %s already exists in order %s", orderItem.getId(), getId()));
    }

    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Can not add OrderItem, Order is in state %s", orderState));
    }

    items.add(Objects.requireNonNull(orderItem));

    updateMetadata();
    updateTotals();
  }

  public void addOrderPayment(OrderPayment orderPayment)
  {
    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

    if (containsOrderPaymentId(Objects.requireNonNull(orderPayment).getId()))
    {
      throw new RuntimeException(String.format("OrderPayment with id %s already exists in order %s", orderPayment.getId(), getId()));
    }

    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Impossible to add OrderPayment, Order is in state %s", orderState));
    }

    payments.add(Objects.requireNonNull(orderPayment));

    updateMetadata();
    updateTotals();

  }

  protected boolean containsOrderItemId(OrderItemId orderItemId)
  {
    return items.stream()
            .anyMatch(orderItem -> orderItem.getId().equals(orderItemId));
  }

  protected boolean containsOrderPaymentId(OrderPaymentId orderPaymentId)
  {
    return payments.stream()
            .anyMatch(orderPayment -> orderPayment.getId().equals(orderPaymentId));
  }

  public void completeOrder()
  {
    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Impossible to add OrderPayment, Order is in state %s", orderState));
    }

    if (!isOrderPaid())
    {
      throw new RuntimeException("Impossible to complete order, Order is not paid off.");
    }


    updateState(OrderStateEnum.COMPLETED);
    updateMetadata();
    updateTotals();

  }

  protected void updateMetadata()
  {
    this.metadata = metadata.incrementVersion();
  }

  private void updateState(OrderStateEnum state)
  {
    this.orderState = state;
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

    // TODO: take into account the currency of the authorized payment
    BigDecimal amountPaid = payments.stream()
            .filter(p -> !p.isVoided())
            .map(OrderPayment::getAuthorizedAmount)
            .map(CurrencyAmount::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    BigDecimal changeDue = amountPaid.subtract(netAmount);

    // return totals object
    totals = OrderTotal.newBuilder()
            .itemCount(itemCount)
            .netAmount(new CurrencyAmount(Currency.getInstance("EUR"), netAmount))
            .changeDue(new CurrencyAmount(Currency.getInstance("EUR"), changeDue))
            .build();
  }

}
