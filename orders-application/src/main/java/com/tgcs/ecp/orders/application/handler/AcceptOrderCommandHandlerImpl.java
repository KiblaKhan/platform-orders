package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.AcceptOrderCommand;
import com.tgcs.ecp.orders.api.command.AcceptOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AcceptOrderCommandHandler;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AcceptOrderCommandHandlerImpl implements AcceptOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(AcceptOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public AcceptOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public AcceptOrderCommandResponse execute(AcceptOrderCommand command)
  {
    var order = repository
        .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
        .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    order.acceptOrder();

    var persistedOrder = repository.save(order);

    return AcceptOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }
}
