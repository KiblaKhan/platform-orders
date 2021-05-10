package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;


// TODO: Handle in Story B-61656 (https://www6.v1host.com/ToshibaGCS/story.mvc/Summary?oidToken=Story%3A875858)
public interface OrdersDomainService
{
  Order createOrder(Order order);

  Order cancelOrder(OrderId orderId);

  Order addItemToOrder(Order order, int entityVersion, OrderItem item);

  Order voidItemOnOrder(Order order, int entityVersion, OrderItemId orderItemId);

  Order changeItemQuantity(Order order, int entityVersion, OrderItemId orderItemId);

  Order changeItemUnitPrice(Order order, int entityVersion, OrderItemId orderItemId);

  Order addPaymentToOrder(Order order, int entityVersion, Tender tender, CurrencyAmount authorizedAmount);
  
  Order voidPaymentOnOrder(Order order, int entityVersion, OrderPaymentId orderPaymentId);
}
