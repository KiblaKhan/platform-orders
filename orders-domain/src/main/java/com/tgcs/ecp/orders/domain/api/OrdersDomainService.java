package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.aggregate.Order;

import java.math.BigDecimal;

public interface OrdersDomainService
{
  Order createOrder();
  Order cancelOrder(String orderId);
  Order addItemToOrder(String orderId, int entityVersion, String skuId, String itemId, BigDecimal quantity);
  Order voidItemOnOrder(String orderId, int entityVersion, String orderItemId);
  Order changeItemQuantity(String orderId, int entityVersion, String orderItemId, BigDecimal quantity);
  Order changeItemUnitPrice(String orderId, int entityVersion, String orderItemId, BigDecimal price);
  Order addPaymentToOrder(String orderId, int entityVersion, String orderItemId, String tenderId, BigDecimal authorizedAmount);
  Order voidPaymentOnOrder(String orderId, int entityVersion, String orderPaymentId);
}
