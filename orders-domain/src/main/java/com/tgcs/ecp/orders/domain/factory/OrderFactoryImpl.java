package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;


public class OrderFactoryImpl implements OrderFactory
{
  private final StringIdGenerator stringIdGenerator;

  public OrderFactoryImpl(StringIdGenerator stringIdGenerator)
  {
    this.stringIdGenerator = stringIdGenerator;
  }

  public Order create()
  {
    return Order.newBuilder().orderId(new OrderId(this.stringIdGenerator.generateId())).build();
  }

}
