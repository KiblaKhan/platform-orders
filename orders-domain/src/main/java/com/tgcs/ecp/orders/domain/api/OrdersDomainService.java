package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

public interface OrdersDomainService
{
  Order createOrder(Order order);

  Order cancelOrder(OrderId orderId);

  Order addItemToOrder(Order order, int entityVersion, OrderItem item);

  Order voidItemOnOrder(Order order, int entityVersion, OrderItem orderItem);

  Order changeItemQuantity(Order order, int entityVersion, OrderItem item);

  Order changeItemUnitPrice(Order order, int entityVersion, OrderItem item);

  Order addPaymentToOrder(Order order, int entityVersion, Tender tender, CurrencyAmount authorizedAmount);
  
  Order voidPaymentOnOrder(Order order, int entityVersion, OrderPayment orderPayment);
}
