package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.aggregate.Order;

import java.util.Currency;

public interface OrderFactory
{
  Order create(Currency currency);
}
