package com.tgcs.ecp.orders.application;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.factory.OrderFactory;
import com.tgcs.ecp.orders.repository.OrdersRepository;

// TODO: not really sure where this thing should live and what it should do other than new()-ing an Order with an id. Can't go in domain as it has a repository dependency.
public class OrderFactoryImpl implements OrderFactory
{
  private final OrdersRepository repository;

  public OrderFactoryImpl(OrdersRepository repository)
  {
    this.repository = repository;
  }

  public Order create()
  {
    return new Order(repository.generateId());
  }

}
