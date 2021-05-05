package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.api.command.CreateOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.CreateOrderCommandHandler;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.factory.OrderFactory;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(CreateOrderCommandHandlerImpl.class);

  private final OrdersDomainService service;
  private final OrdersRepository repository;
  private final OrderMapper mapper;
  private final OrderFactory orderFactory;

  public CreateOrderCommandHandlerImpl(OrdersDomainService service, OrdersRepository repository, OrderMapper mapper, OrderFactory orderFactory)
  {
    this.service = service;
    this.repository = repository;
    this.mapper = mapper;
    this.orderFactory = orderFactory;
  }

  @Override
  public CreateOrderCommandResponse execute(CreateOrderCommand command)
  {
    var order = orderFactory.create();

    var returnedOrder = this.service.createOrder(order);

    var persistedOrder = this.repository.save(returnedOrder);

    return CreateOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }
}
