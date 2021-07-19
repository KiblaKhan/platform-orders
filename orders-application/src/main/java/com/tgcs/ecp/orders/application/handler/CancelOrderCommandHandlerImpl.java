package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.CancelOrderCommand;
import com.tgcs.ecp.orders.api.command.CancelOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.VoidItemOnOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.CancelOrderCommandHandler;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CancelOrderCommandHandlerImpl implements CancelOrderCommandHandler
{

  private static final Logger logger = LoggerFactory.getLogger(VoidItemOnOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public CancelOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public CancelOrderCommandResponse execute(CancelOrderCommand command)
  {
    var order = repository
            .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    order.cancelOrder();

    var persistedOrder = repository.save(order);

    return CancelOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
