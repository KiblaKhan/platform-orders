package com.tgcs.ecp.orders.domain.service;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;

public class OrdersDomainServiceImpl implements OrdersDomainService
{
  @Override
  public Order createOrder(Order order)
  {
    validateOrder(order, 1);

    return order;
  }

  @Override
  public Order cancelOrder(Order order, int entityVersion)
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
  public Order addPaymentToOrder(Order order, int entityVersion, OrderPayment payment)
  {
    validateOrder(order, entityVersion);

    order.addOrderPayment(payment);

    return order;

  }

  @Override
  public Order voidPaymentOnOrder(Order order, int entityVersion, OrderPaymentId orderPaymentId)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order completeOrder(Order order, int entityVersion)
  {
    validateOrder(order, entityVersion);

    order.completeOrder();

    return order;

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
