package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.entities.OrderItem;

public interface OrderItemFactory
{
  OrderItem create(String catalogId, String itemId);
}
