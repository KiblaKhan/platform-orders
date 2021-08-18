package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.items.domain.ids.CatalogItemId;
import com.tgcs.ecp.items.domain.valueobjects.ItemLink;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethod;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstruct;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    CatalogItem item = itemService.getItem(command.getItemId() != null ? command.getItemId() : command.getSkuId());

    String itemIdentifier = command.getSkuId() != null && !command.getSkuId().isEmpty() ? command.getSkuId() : command.getItemId();
    OrderItem orderItem = orderItemFactory.create(item, command.getQuantity(), itemIdentifier,
            entryMethodMapper.convertToEntity(command.getEntryMethod()), order.getCurrency(), orderItemInputAttributes);

    orderValidationService.validateAddOrderItemToOrder(order, orderItem);

    order.addOrderItem(orderItem);

    getLinkedItems(orderItem, new HashSet<>()).forEach(order::addOrderItem);

    var persistedOrder = repository.save(order);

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
  private List<OrderItem> getLinkedItems(OrderItem orderItem, Set<CatalogItemId> parents)
  {
    List<OrderItem> linkedItems = new ArrayList<>();
    parents.add(orderItem.getItem().getId());

    for (ItemLink childItem : orderItem.getItem().getLinkedItems())
    {
      if (!parents.contains(childItem.getCatalogItemId()))
      {
        var item = itemService.getItem(childItem.getCatalogItemId().toString());
        var linkedItem = orderItemFactory.create(item, orderItem.getQuantity(),
                null,
                EntryMethod.AUTOMATIC,
                orderItem.getCurrency(),
                new OrderItemInputAttributes(new HashMap<>()));
        linkedItem.setParentOrderItemId(orderItem.getId());
        linkedItems.add(linkedItem);
        linkedItems.addAll(getLinkedItems(linkedItem, new HashSet<>(parents)));
      }
    }

    return linkedItems;
  }
}
