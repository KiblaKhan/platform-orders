package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.model.Order;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface SpringDataOrdersRepository extends PagingAndSortingRepository<Order, String>, QueryByExampleExecutor<Order>
{
}
