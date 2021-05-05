package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
import com.tgcs.ecp.orders.application.OrderItemFactoryImpl;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AddItemToOrderCommandHandlerImpl implements AddItemToOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(CreateOrderCommandHandlerImpl.class);

  private final OrdersDomainService service;
  private final OrdersRepository repository;
  private final OrderMapper mapper;
  private final OrderItemFactory orderItemFactory;

  public AddItemToOrderCommandHandlerImpl(OrdersDomainService service, OrdersRepository repository, OrderMapper mapper,
                                          OrderItemFactory orderItemFactory)
  {
    this.service = service;
    this.repository = repository;
    this.mapper = mapper;
    this.orderItemFactory = orderItemFactory;
  }

  @Override
  public AddItemToOrderCommandResponse execute(AddItemToOrderCommand command)
  {
    var order = repository.findById(new OrderId(command.getOrderId()));

    if (order.isEmpty())
    {
      throw new RuntimeException("Order not found");
    }

    var orderItem = orderItemFactory.create("", command.getItemId());
    orderItem.setQuantity(command.getQuantity());

    var returnedOrder = service.addItemToOrder(order.get(), command.getEntityVersion(), orderItem);

    var persistedOrder = repository.save(returnedOrder);

    return AddItemToOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }
}
