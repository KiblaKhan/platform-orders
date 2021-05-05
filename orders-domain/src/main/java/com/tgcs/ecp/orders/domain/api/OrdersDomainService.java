package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.math.BigDecimal;

public interface OrdersDomainService
{
  Order createOrder(Order order);

  Order cancelOrder(String orderId);

  Order addItemToOrder(Order order, int entityVersion, OrderItem item);

  Order voidItemOnOrder(String orderId, int entityVersion, String orderItemId);

  Order changeItemQuantity(String orderId, int entityVersion, String orderItemId, BigDecimal quantity);

  Order changeItemUnitPrice(String orderId, int entityVersion, String orderItemId, BigDecimal price);

  Order addPaymentToOrder(String orderId, int entityVersion, Tender tender, CurrencyAmount authorizedAmount);
  
  Order voidPaymentOnOrder(String orderId, int entityVersion, String orderPaymentId);
}
