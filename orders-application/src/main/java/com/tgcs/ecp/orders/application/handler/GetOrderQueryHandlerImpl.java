package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.handler.GetOrderQueryHandler;
import com.tgcs.ecp.orders.api.query.GetOrderQuery;
import com.tgcs.ecp.orders.api.query.GetOrderQueryResponse;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetOrderQueryHandlerImpl implements GetOrderQueryHandler
{
  private static final Logger logger = LoggerFactory.getLogger(CreateOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public GetOrderQueryHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public GetOrderQueryResponse execute(GetOrderQuery query)
  {
    // TODO: what role does the DomainService play? 

    var order = repository.findById(new OrderId(query.getOrderId()));

    if (order.isPresent())
    {
      return GetOrderQueryResponse
          .builder()
          .orderDto(mapper.convertToDto(order.get()))
          .build();
    }
    else
    {
      // TODO: replace this with a proper error.
      throw new RuntimeException("Order not found");
    }
  }
}
