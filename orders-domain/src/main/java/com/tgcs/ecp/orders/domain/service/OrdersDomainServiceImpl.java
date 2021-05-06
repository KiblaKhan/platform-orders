package com.tgcs.ecp.orders.domain.service;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.math.BigDecimal;

public class OrdersDomainServiceImpl implements OrdersDomainService
{
  @Override
  public Order createOrder(Order order)
  {
    validateOrder(order, order.getMetadata().getEntityVersion());

    return order;
  }

  @Override
  public Order cancelOrder(String orderId)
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
  public Order voidItemOnOrder(String orderId, int entityVersion, String orderItemId)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order changeItemQuantity(String orderId, int entityVersion, String orderItemId, BigDecimal quantity)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order changeItemUnitPrice(String orderId, int entityVersion, String orderItemId, BigDecimal price)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order addPaymentToOrder(String orderId, int entityVersion, Tender tender, CurrencyAmount authorizedAmount)
  {
    throw new UnsupportedOperationException();
  }

  @Override
  public Order voidPaymentOnOrder(String orderId, int entityVersion, String orderPaymentId)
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
