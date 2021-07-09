package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.domain.valueobjects.ItemLink;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    this.entryMethodMapper = entryMethodMapper;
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
    getLinkedItems(orderItem, new HashSet<>()).forEach(order::addOrderItem);

    logger.trace("persist order");
    var persistedOrder = repository.save(order);

    logger.trace("AddItemToOrderCommandHandlerImpl::execute return order response");
    return AddItemToOrderCommandResponse.builder()
        .orderDto(mapper.convertToDto(persistedOrder))
        .build();
  }

  /**
   * Iterates through linked items list recursively and returns a list with Order Items.
   *
   * @param orderItem the parent item for which the linked items are added
   * @param parents   a set with items ids to keep track of parents and avoid loops
   * @return an OrderItem list containing all the linked items
   */
  private List<OrderItem> getLinkedItems(OrderItem orderItem, Set<String> parents)
  {
    List<OrderItem> linkedItems = new ArrayList<>();
    parents.add(orderItem.getItem().getId().toString());

    for (ItemLink childItem : orderItem.getItem().getLinkedItems())
    {
      if (!parents.contains(childItem.getCatalogItemId().toString()))
      {
        var linkedItem = orderItemFactory.create(childItem.getCatalogItemId().toString(), orderItem.getQuantity(),
                childItem.getCatalogItemId().toString(), EntryMethodEnum.AUTOMATIC);
        linkedItem.setParentItemId(orderItem.getItem().getId().toString());
        linkedItems.add(linkedItem);
        linkedItems.addAll(getLinkedItems(linkedItem, new HashSet<>(parents)));
      }
    }

    return linkedItems;
  }
}
