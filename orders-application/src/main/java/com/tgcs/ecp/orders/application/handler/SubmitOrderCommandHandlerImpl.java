package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.SubmitOrderCommand;
import com.tgcs.ecp.orders.api.command.SubmitOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.SubmitOrderCommandHandler;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SubmitOrderCommandHandlerImpl implements SubmitOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(SubmitOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public SubmitOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public SubmitOrderCommandResponse execute(SubmitOrderCommand command)
  {
    var order = repository
            .findByIdAndEntityVersion(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> {
              logger.error(String.format("Order %s not found.", command.getOrderId()));
              throw new RuntimeException(String.format("Order %s not found.", command.getOrderId()));
            });

    order.submitOrder();

    var persistedOrder = repository.save(order);

    return SubmitOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
