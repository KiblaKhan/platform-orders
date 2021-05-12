package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.framework.mapper.Mapper;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.model.OrderDto;

public interface OrderMapper extends Mapper<OrderDto, Order>
{
}
