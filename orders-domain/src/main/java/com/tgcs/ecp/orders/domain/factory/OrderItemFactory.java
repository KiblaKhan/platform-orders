package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.entities.OrderItem;

public interface OrderItemFactory
{
  OrderItem createOrderItem(String catalogId, String itemId);
}
