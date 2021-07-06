package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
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
  private final EntryMethodMapperMapstruct entryMethodMapper;

  public AddItemToOrderCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper, OrderItemFactory orderItemFactory,
                                          EntryMethodMapperMapstruct entryMethodMapper)
  {
    this.repository = repository;
    this.mapper = mapper;
    this.orderItemFactory = orderItemFactory;
    this. entryMethodMapper = entryMethodMapper;
  }

  @Override
  public AddItemToOrderCommandResponse execute(AddItemToOrderCommand command)
  {
    logger.trace("AddItemToOrderCommandHandlerImpl::execute");

    logger.trace("lookup order");
    var order = repository
        .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
        .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    logger.trace("lookup item");
    var orderItem = orderItemFactory.create(command.getItemId(), command.getQuantity(), command.getSkuId(),
            entryMethodMapper.convertToEntity(command.getEntryMethod()));

    logger.trace("add item");
    order.addOrderItem(orderItem);

    logger.trace("add linked items");
    addLinkedItemsToOrder(order, orderItem);

    logger.trace("persist order");
    var persistedOrder = repository.save(order);

    logger.trace("AddItemToOrderCommandHandlerImpl::execute return order response");
    return AddItemToOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }

  /**
   * Iterate in a Linked Items list and add them to the order.
   *
   * @param order     to which linked items are added
   * @param orderItem for which we add the linked items
   */
  private void addLinkedItemsToOrder(Order order, OrderItem orderItem)
  {
    // TODO check for linked items of linked items? / check for loops?

    logger.trace("get linked items");
    var linkedItemsList = orderItem.getItem().getLinkedItems();

    logger.trace("get parent id");
    var parentItemId = orderItem.getId().toString();

    logger.trace("add linked items to order");
    linkedItemsList.forEach(itemLink -> {
      var linkedItem = orderItemFactory.create(itemLink.getCatalogItemId().toString(), orderItem.getQuantity(), itemLink.getCatalogItemId().toString(),
              EntryMethodEnum.AUTOMATIC);
      linkedItem.setParentItemId(parentItemId);
      order.addOrderItem(linkedItem);
    });
  }
}
