package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.domain.aggregate.Order;

import java.util.Currency;

public class OrderFactoryImpl implements OrderFactory
{
  private final StringIdGenerator stringIdGenerator;

  public OrderFactoryImpl(StringIdGenerator stringIdGenerator)
  {
    this.stringIdGenerator = stringIdGenerator;
  }

  public Order create(String currencyCode)
  {
    return Order.newBuilder().orderId(this.stringIdGenerator.generateId()).currency(Currency.getInstance(currencyCode)).build();
  }
}
