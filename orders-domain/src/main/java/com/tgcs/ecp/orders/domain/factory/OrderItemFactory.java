package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;

import java.math.BigDecimal;

public interface OrderItemFactory
{
  OrderItem create(String itemId);

  OrderItem create(String itemId, BigDecimal quantity, String skuId, EntryMethodEnum entryMethod);
}
