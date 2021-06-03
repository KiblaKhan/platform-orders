package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.handler.GetOrderQueryHandler;
import com.tgcs.ecp.orders.api.query.GetOrderQuery;
import com.tgcs.ecp.orders.api.query.GetOrderQueryResponse;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetOrderQueryHandlerImpl implements GetOrderQueryHandler
{
  private static final Logger logger = LoggerFactory.getLogger(GetOrderQueryHandlerImpl.class);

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
    var order = repository
        .findById(new OrderId(query.getOrderId()))
        // TODO: return a noResult() response instead of exception. See Story B-61832 (https://www6.v1host.com/ToshibaGCS/story.mvc/Summary?oidToken=Story%3A877328)
        .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(query.getOrderId())));

    return GetOrderQueryResponse
        .builder()
        .orderDto(mapper.convertToDto(order))
        .build();

  }
}
