package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.VoidPaymentOnOrderCommand;
import com.tgcs.ecp.orders.api.command.VoidPaymentOnOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.VoidPaymentOnOrderCommandHandler;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VoidPaymentOnOrderCommandHandlerImpl implements VoidPaymentOnOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(VoidPaymentOnOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public VoidPaymentOnOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }


  @Override
  public VoidPaymentOnOrderCommandResponse execute(VoidPaymentOnOrderCommand command)
  {
    var order = repository
            .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    order.voidOrderPayment(new OrderPaymentId(command.getOrderPaymentId()));

    var persistedOrder = repository.save(order);

    return VoidPaymentOnOrderCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
