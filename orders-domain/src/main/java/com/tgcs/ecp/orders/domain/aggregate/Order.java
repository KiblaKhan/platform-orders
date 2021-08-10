package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.core.AbstractEntity;
import com.tgcs.ecp.domain.core.AggregateRoot;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.OrderState;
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
  private OrderState state;
  private Map<String, Object> attributes;
  private Metadata metadata;
  private Currency currency;

  private Order(Builder builder)
  {
    super(builder.orderId);
    this.currency = Objects.requireNonNull(builder.currency);
    this.items = builder.items;
    this.payments = builder.payments;
    this.totals = builder.totals;
    this.state = builder.state;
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

  public OrderState getState()
  {
    return state;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
  }

  public Currency getCurrency()
  {
    return currency;
  }

  public Metadata getMetadata()
  {
    return metadata;
  }

  protected boolean isFinalized()
  {
    return state == OrderState.COMPLETED || state == OrderState.CANCELLED;
  }

  protected boolean isAccepted()
  {
    return state == OrderState.ACCEPTED;
  }

  protected boolean isActive()
  {
    return (state == OrderState.BASKET || state == OrderState.CHECKOUT);
  }

  public void addOrderItem(OrderItem orderItem)
  {
    Objects.requireNonNull(orderItem);

    if (isFinalized())
    {
      throw new EcpException(OrdersText.orderAddItemOtherState(orderItem.getId(), getId(), state));
    }

    if (items.containsOrderItem(orderItem.getId()))
    {
      throw new EcpException(OrdersText.duplicateOrderItem(orderItem.getId(), getId()));
    }

    if (orderItem.getItem().isBlockedForSale())
    {
      throw new EcpException(OrdersText.orderAddItemBlockedForSale(orderItem.getItem().getDescription()));
    }

    items.addOrderItem(orderItem);

    updateTotals();

  }

  public void addOrderPayment(OrderPayment orderPayment)
  {
    Objects.requireNonNull(orderPayment);

    if (isFinalized())
    {
      throw new EcpException(OrdersText.orderAddPaymentOtherState(orderPayment.getId(), getId(), state));
    }

    if (payments.containsPayment(orderPayment.getId()))
    {
      throw new EcpException(OrdersText.duplicateOrderPayment(orderPayment.getId(), getId()));
    }

    if (this.totals.getAmount().getAmount().compareTo(BigDecimal.ZERO) < 0)
    {
      throw new EcpException(OrdersText.orderTotalNegative());
    }

    payments.addPayment(orderPayment);

    updateTotals();
  }

  public void acceptOrder()
  {
    if (isFinalized())
    {
      throw new EcpException(OrdersText.orderAcceptOtherState(getId(), state));
    }

    if (!payments.isEqualOrOverAmount(totals.getAmount().getAmount()))
    {
      throw new EcpException(OrdersText.orderNotFullyPaid(getId()));
    }

    updateState(OrderState.ACCEPTED);

    // TODO: Perform additional logic (e.g. order preparation, delivery, etc.). For the time being, we just move the order to completed state here.
    updateState(OrderState.COMPLETED);

  }

  public void cancel()
  {
    if (isAccepted() || isActive())
    {
      payments.getPayments().forEach(i -> {
        if (!i.isVoided())
        {
          throw new EcpException(OrdersText.orderCancelOrderPaymentNotVoided());
        }
      });

      updateState(OrderState.CANCELLED);
    }
    else
    {
      throw new EcpException(OrdersText.orderCancelInvalidState(state));
    }
  }

  public void voidOrderItem(OrderItemId orderItemId)
  {
    Objects.requireNonNull(orderItemId);

    if (isFinalized())
    {
      throw new EcpException(OrdersText.orderVoidItemOtherState(orderItemId, getId(), state));
    }

    items.voidOrderItem(orderItemId);
    updateTotals();
  }

  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (isFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItemId.toString(), getId(), state));
    }

    items.changeItemQuantity(orderItemId, quantity);
    updateTotals();
  }

  public void voidOrderPayment(OrderPaymentId orderPaymentId)
  {
    Objects.requireNonNull(orderPaymentId);

    if (!isActive())
    {
      throw new EcpException(OrdersText.orderVoidPaymentOtherState(orderPaymentId, getId(), state));
    }

    payments.voidOrderPayment(orderPaymentId);
    updateTotals();
  }

  private void updateTotals()
  {
    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
            .currency(currency)
            .itemCount(items.getActiveItemsCount())
            .amount(items.getAmount())
            .amountWithoutTax(items.getAmountWithoutTax())
            .paidAmount(payments.getPaidAmount())
            .build();
  }

  public void updateMetadata()
  {
    this.metadata = metadata.modified();
  }

  private void updateState(OrderState state)
  {
    this.state = state;
  }

  public static final class Builder
  {
    private OrderId orderId;
    private OrderItems items;
    private OrderPayments payments;
    private OrderTotal totals;
    private OrderState state;
    private Map<String, Object> attributes;
    private Currency currency;
    private Metadata metadata;

    private Builder()
    {
      this.orderId = null;
      this.items = null;
      this.payments = null;
      this.totals = null;
      this.state = OrderState.BASKET;
      this.attributes = new HashMap<>();
      this.currency = null;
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

    public Builder state(OrderState state)
    {
      this.state = Objects.requireNonNull(state);
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      this.attributes = Objects.requireNonNull(attributes);
      return this;
    }

    public Builder currency(Currency currency)
    {
      this.currency = Objects.requireNonNull(currency);
      return this;
    }

    public Builder metadata(Metadata metadata)
    {
      this.metadata = Objects.requireNonNull(metadata);
      return this;
    }

    public Order build()
    {
      Objects.requireNonNull(currency);

      if (this.items == null)
      {
        this.items = new OrderItems(currency);
      }

      if (this.payments == null)
      {
        this.payments = new OrderPayments(currency);
      }

      this.totals =
              this.totals == null ? OrderTotal.newBuilder().currency(currency).build() : totals.newBuilderFromInstance().currency(currency).build();

      return new Order(this);
    }
  }
}
