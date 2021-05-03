package com.tgcs.ecp.orders.repository;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.repository.core.Repository;

public interface OrdersRepository extends Repository<OrderId, Order>
{
}
