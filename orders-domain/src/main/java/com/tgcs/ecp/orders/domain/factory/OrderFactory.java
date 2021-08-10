package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.valueobjects.OrderState;

import java.util.Currency;

public interface OrderFactory
{
  Order create(Currency currency, OrderState orderState);
}
