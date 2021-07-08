package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstruct;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AddItemToOrderCommandHandlerImpl implements AddItemToOrderCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(AddItemToOrderCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;
  private final OrderItemFactory orderItemFactory;
  private final ItemService itemService;
  private final EntryMethodMapperMapstruct entryMethodMapper;
  private final OrderValidationService orderValidationService;

  public AddItemToOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper, OrderItemFactory orderItemFactory, ItemService itemService,
                                          EntryMethodMapperMapstruct entryMethodMapper, OrderValidationService orderValidationService)
  {
    this.repository = repository;
    this.mapper = mapper;
    this.orderItemFactory = orderItemFactory;
    this.itemService = itemService;
    this.entryMethodMapper = entryMethodMapper;
    this.orderValidationService = orderValidationService;
  }

  @Override
  public AddItemToOrderCommandResponse execute(AddItemToOrderCommand command)
  {
    var order = repository
        .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
        .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    OrderItemInputAttributes orderItemInputAttributes = new OrderItemInputAttributes(command.getInputAttributes());

    CatalogItem item = itemService.getItem(command.getItemId());

    OrderItem orderItem = orderItemFactory.create(item, command.getQuantity(), command.getSkuId(),
            entryMethodMapper.convertToEntity(command.getEntryMethod()), orderItemInputAttributes);

    orderValidationService.validateAddOrderItemToOrder(order, orderItem);

    order.addOrderItem(orderItem);

    var persistedOrder = repository.save(order);

    return AddItemToOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }
}
