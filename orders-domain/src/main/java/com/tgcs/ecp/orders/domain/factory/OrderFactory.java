package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.aggregate.Order;

public interface OrderFactory
{
  Order create(String currencyCode);
}
