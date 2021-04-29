package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.model.OrderDto;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface SpringDataOrdersRepository extends PagingAndSortingRepository<OrderDto, String>, QueryByExampleExecutor<OrderDto>
{
}
