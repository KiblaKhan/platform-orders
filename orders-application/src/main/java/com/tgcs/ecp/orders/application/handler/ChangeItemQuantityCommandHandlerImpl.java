package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.ChangeItemQuantityCommand;
import com.tgcs.ecp.orders.api.command.ChangeItemQuantityCommandResponse;
import com.tgcs.ecp.orders.api.handler.ChangeItemQuantityCommandHandler;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChangeItemQuantityCommandHandlerImpl implements ChangeItemQuantityCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(ChangeItemQuantityCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public ChangeItemQuantityCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public ChangeItemQuantityCommandResponse execute(ChangeItemQuantityCommand command)
  {
    logger.trace("ChangeItemQuantityCommandHandlerImpl::execute");

    logger.trace("lookup order");
    var order = repository
            .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    logger.trace("lookup item from the order");
    var orderItem = order.getItems().getItemById(new OrderItemId(command.getOrderItemId()));

    logger.trace("update item quantity");
    order.changeItemQuantity(new OrderItemId(command.getOrderItemId()), command.getQuantity());

    logger.trace("persist order");
    var persistedOrder = repository.save(order);

    logger.trace("AddItemToOrderCommandHandlerImpl::execute return order response");
    return ChangeItemQuantityCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
