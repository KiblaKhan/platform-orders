package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.text.OrdersText;

import java.math.BigDecimal;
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

  protected boolean isOrderFinalized()
  {
    return orderState == OrderStateEnum.COMPLETED;
  }

  public void addOrderItem(OrderItem orderItem)
  {
    Objects.requireNonNull(orderItem);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderAddItemOtherState(orderItem.getId(), getId(), orderState));
    }

    if (items.containsOrderItem(orderItem.getId()))
    {
      throw new EcpException(OrdersText.duplicateOrderItem(orderItem.getId(), getId()));
    }

    items.addOrderItem(orderItem);

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
        .itemCount(items.getActiveItemsCount())
        .amount(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmount()))
        .amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmountWithoutTax()))
        .build();

  }

  public void addOrderPayment(OrderPayment orderPayment)
  {
    Objects.requireNonNull(orderPayment);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderAddPaymentOtherState(orderPayment.getId(), getId(), orderState));
    }

    if (payments.containsPayment(orderPayment.getId()))
    {
      throw new EcpException(OrdersText.duplicateOrderPayment(orderPayment.getId(), getId()));
    }

    payments.addPayment(orderPayment);

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
        .paidAmount(new CurrencyAmount(Currency.getInstance("EUR"), payments.getPaidAmount()))
        .build();
  }

  public void submitOrder()
  {
    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderSubmitOtherState(getId(), orderState));
    }

    if (!payments.isEqualOrOverAmount(totals.getAmount().getAmount()))
    {
      throw new EcpException(OrdersText.orderNotFullyPaid(getId()));
    }

    updateState(OrderStateEnum.SUBMITTED);

    // TODO: Perform additional logic (e.g. order preparation, delivery, etc.). For the time being, we just move the order to completed state here.
    updateState(OrderStateEnum.COMPLETED);

  }

  public void voidOrderItem(OrderItemId orderItemId)
  {
    Objects.requireNonNull(orderItemId);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderVoidItemOtherState(orderItemId, getId(), orderState));
    }

    items.voidOrderItem(orderItemId);

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
            .itemCount(items.getActiveItemsCount())
            .amount(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmount()))
            .amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmountWithoutTax()))
            .build();
  }

  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (!items.containsOrderItem(orderItemId))
    {
      throw new NotFoundException(OrdersText.orderChangeItemQuantityItemNotPresent(orderItemId, getId()));
    }

    if (items.getItemById(orderItemId).isVoided())
    {
      throw new EcpException(OrdersText.orderChangeItemAlreadyVoided(orderItemId, getId()));
    }

    if (!items.getItemById(orderItemId).getItem().isQuantityChangeAllowed())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed(orderItemId, getId()));
    }

    if (quantity.compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero(orderItemId.toString(), getId()));
    }

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItemId.toString(), getId(), orderState));
    }

    items.changeItemQuantity(orderItemId, quantity);

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
            .itemCount(items.getActiveItemsCount())
            .amount(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmount()))
            .amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmountWithoutTax()))
            .build();
  }

  public void updateMetadata()
  {
    this.metadata = metadata.modified();
  }

  private void updateState(OrderStateEnum state)
  {
    this.orderState = state;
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

    public Builder orderId(String orderId)
    {
      this.orderId = new OrderId(Objects.requireNonNull(orderId));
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
}
