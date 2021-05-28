package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;

import java.util.Collections;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Order extends AbstractEntity<OrderId> implements AggregateRoot
{
  private OrderItems items;
  private OrderPayments payments;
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

  public OrderItems getItems()
  {
    return items;
  }

  public OrderPayments getPayments()
  {
    return payments;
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
    private OrderItems items;
    private OrderPayments payments;
    private OrderTotal totals;
    private OrderStateEnum orderState;
    private Map<String, Object> attributes;
    private Metadata metadata;

    private Builder()
    {
      this.orderId = null;
      this.items = new OrderItems();
      this.payments = new OrderPayments();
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

    public Builder items(OrderItems items)
    {
      this.items = Objects.requireNonNull(items);
      return this;
    }

    public Builder payments(OrderPayments payments)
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

  public void addOrderItem(OrderItem orderItem)
  {
    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

    if (items.containsOrderItem(Objects.requireNonNull(orderItem).getId()))
    {
      throw new RuntimeException(String.format("OrderItem with id %s already exists in order %s", orderItem.getId(), getId()));
    }

    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Can not add OrderItem, Order is in state %s", orderState));
    }

    items.addOrderItem(Objects.requireNonNull(orderItem));

    updateMetadata();

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
            .itemCount(items.getActiveItemsCount())
            .amount(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmount()))
            .amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmountWithoutTax()))
            .build();

  }

  public void addOrderPayment(OrderPayment orderPayment)
  {
    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Impossible to add OrderPayment, Order is in state %s", orderState));
    }

    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

    if (payments.containsPayment(orderPayment.getId()))
    {
      throw new RuntimeException(String.format("OrderPayment with id %s already exists in order %s", orderPayment.getId(), getId()));
    }

    payments.addPayment(orderPayment);

    updateMetadata();

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
            .paidAmount(new CurrencyAmount(Currency.getInstance("EUR"), payments.getPaidAmount()))
            .build();
  }

  public void submitOrder()
  {
    // TODO: replace these RuntimeExceptions with actual domain exceptions later on. See B-58976.

    if (isOrderFinalized())
    {
      throw new RuntimeException(String.format("Impossible to submit the order, Order is in state %s", orderState));
    }

    if (!payments.isEqualOrOverAmount(totals.getAmount().getAmount()))
    {
      throw new RuntimeException("Impossible to submit order, Order is not paid off.");
    }

    updateState(OrderStateEnum.SUBMITTED);
    updateMetadata();

    // TODO: Perform additional logic (e.g. order preparation, delivery, etc.). For the time being, we just move the order to completed state here.
    updateState(OrderStateEnum.COMPLETED);

  }

  protected void updateMetadata()
  {
    this.metadata = metadata.incrementVersion();
  }

  private void updateState(OrderStateEnum state)
  {
    this.orderState = state;
  }

}
