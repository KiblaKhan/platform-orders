package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.SubmitOrderCommand;
import com.tgcs.ecp.orders.api.command.SubmitOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.SubmitOrderCommandHandler;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SubmitOrderCommandHandlerImpl implements SubmitOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(SubmitOrderCommandHandlerImpl.class);

  private final OrdersDomainService service;
  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public SubmitOrderCommandHandlerImpl(OrdersDomainService service, OrdersRepository repository, OrderMapper mapper)
  {
    this.service = service;
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public SubmitOrderCommandResponse execute(SubmitOrderCommand command)
  {
    var order = repository
            .findById(new OrderId(command.getOrderId()))
            .orElseThrow(() -> {
              logger.error(String.format("Order %s not found.", command.getOrderId()));
              throw new RuntimeException(String.format("Order %s not found.", command.getOrderId()));
            });

    var submitOrder = service.submitOrder(order, command.getEntityVersion());

    var persistedOrder = repository.save(submitOrder);

    return SubmitOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
