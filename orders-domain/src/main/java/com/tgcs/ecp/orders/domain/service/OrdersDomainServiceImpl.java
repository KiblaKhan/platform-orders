package com.tgcs.ecp.orders.domain.service;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

public class OrdersDomainServiceImpl implements OrdersDomainService
{
  @Override
  public Order createOrder(Order order)
  {
    validateOrder(order, order.getMetadata().getEntityVersion());

    return order;
  }

  @Override
  public Order cancelOrder(OrderId orderId)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order addItemToOrder(Order order, int entityVersion, OrderItem item)
  {
    validateOrder(order, entityVersion);

    order.addOrderItem(item);

    return order;
  }

  @Override
  public Order voidItemOnOrder(Order order, int entityVersion, OrderItemId orderItemId)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order changeItemQuantity(Order order, int entityVersion, OrderItemId orderItemId)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order changeItemUnitPrice(Order order, int entityVersion, OrderItemId orderItemId)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order addPaymentToOrder(Order order, int entityVersion, Tender tender, CurrencyAmount authorizedAmount)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order voidPaymentOnOrder(Order order, int entityVersion, OrderPaymentId orderPaymentId)
  {
    throw new UnsupportedOperationException();
  }

  protected void validateOrder(Order order, int entityVersion)
  {
    if (order == null)
    {
      throw new RuntimeException("Order can not be null");
    }

    if (order.getMetadata().getEntityVersion() != entityVersion)
    {
      throw new RuntimeException("Idempotency error, order is at a different version");
    }
  }
}
