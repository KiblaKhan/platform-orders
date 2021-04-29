package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.rootAggregate.Order;

import java.math.BigDecimal;

public interface OrdersDomainService
{
  Order createOrder();
  Order getOrder(String orderId);
  Order cancelOrder(String orderId);
  Order addItemToOrder(String orderId, Integer entityVersion, String skuId, String itemId, BigDecimal quantity);
  Order voidItemOnOrder(String orderId, Integer entityVersion, String orderItemId);
  Order changeItemQuantity(String orderId, Integer entityVersion, String orderItemId, BigDecimal quantity);
  Order changeItemUnitPrice(String orderId, Integer entityVersion, String orderItemId, BigDecimal price);
  Order addPaymentToOrder(String orderId, Integer entityVersion, String orderItemId, String tenderId, BigDecimal authorizedAmount);
  Order voidPaymentOnOrder(String orderId, Integer entityVersion, String orderPaymentId);
}
