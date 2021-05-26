package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AddPaymentToOrderCommandHandler;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactory;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AddPaymentToOrderCommandHandlerImpl implements AddPaymentToOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(AddPaymentToOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;
  private final OrderPaymentFactory orderPaymentFactory;

  public AddPaymentToOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper, OrderPaymentFactory orderPaymentFactory)
  {
    this.repository = repository;
    this.mapper = mapper;
    this.orderPaymentFactory = orderPaymentFactory;
  }

  @Override
  public AddPaymentToOrderCommandResponse execute(AddPaymentToOrderCommand command)
  {
    var order = repository
            .findByIdAndEntityVersion(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> {
              logger.error(String.format("Order %s not found.", command.getOrderId()));
              throw new RuntimeException(String.format("Order %s not found.", command.getOrderId()));
            });

    var orderPayment = orderPaymentFactory.create(command.getTenderId(), command.getAuthorizedAmount().getAmount());

    order.addOrderPayment(orderPayment);

    var persistedOrder = repository.save(order);

    return AddPaymentToOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
