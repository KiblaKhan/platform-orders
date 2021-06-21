package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.VoidItemOnOrderCommand;
import com.tgcs.ecp.orders.api.command.VoidItemOnOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.VoidItemOnOrderCommandHandler;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VoidItemOnOrderCommandHandlerImpl implements VoidItemOnOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(VoidItemOnOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public VoidItemOnOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public VoidItemOnOrderCommandResponse execute(VoidItemOnOrderCommand command)
  {
    logger.trace("VoidItemOnOrderCommandHandlerImpl::execute");

    logger.trace("lookup order");
    var order = repository
            .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    logger.trace("void item");
    order.voidOrderItem(new OrderItemId(command.getOrderItemId()));

    logger.trace("persist order");
    var persistedOrder = repository.save(order);

    logger.trace("VoidItemOnOrderCommandHandlerImpl::execute return order response");
    return VoidItemOnOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
