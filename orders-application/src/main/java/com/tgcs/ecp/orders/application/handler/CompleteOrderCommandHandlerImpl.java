package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.CompleteOrderCommand;
import com.tgcs.ecp.orders.api.command.CompleteOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.CompleteOrderCommandHandler;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CompleteOrderCommandHandlerImpl implements CompleteOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(CompleteOrderCommandHandlerImpl.class);

  private final OrdersDomainService service;
  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public CompleteOrderCommandHandlerImpl(OrdersDomainService service, OrdersRepository repository, OrderMapper mapper)
  {
    this.service = service;
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public CompleteOrderCommandResponse execute(CompleteOrderCommand command)
  {
    var order = repository
            .findById(new OrderId(command.getOrderId()))
            .orElseThrow(() -> {
              logger.error(String.format("Order %s not found.", command.getOrderId()));
              throw new RuntimeException(String.format("Order %s not found.", command.getOrderId()));
            });

    var completedOrder = service.completeOrder(order, command.getEntityVersion());

    var persistedOrder = repository.save(completedOrder);

    return CompleteOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
