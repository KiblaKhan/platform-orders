package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.CurrencyUtil;
import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.api.command.CreateOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.CreateOrderCommandHandler;
import com.tgcs.ecp.orders.domain.factory.OrderFactory;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateOrderCommandHandlerImpl implements CreateOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(CreateOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;
  private final OrderFactory orderFactory;

  public CreateOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper, OrderFactory orderFactory)
  {
    this.repository = repository;
    this.mapper = mapper;
    this.orderFactory = orderFactory;
  }

  @Override
  public CreateOrderCommandResponse execute(CreateOrderCommand command)
  {
    var currency = CurrencyUtil.requireValidCurrency("currencyCode", command.getCurrencyCode());

    var order = orderFactory.create(currency);

    var persistedOrder = this.repository.save(order);

    return CreateOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }
}
