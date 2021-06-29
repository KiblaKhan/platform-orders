package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderItemFactoryImpl implements OrderItemFactory
{
  private static final Logger logger = LoggerFactory.getLogger(OrderItemFactoryImpl.class);

  private final StringIdGenerator stringIdGenerator;
  private final ItemService itemService;

  public OrderItemFactoryImpl(StringIdGenerator stringIdGenerator, ItemService itemService)
  {
    this.stringIdGenerator = stringIdGenerator;
    this.itemService = itemService;
  }

  public OrderItem create(String itemId)
  {
    return create(itemId, BigDecimal.ONE, "", EntryMethodEnum.SCANNED);
  }

  @Override
  public OrderItem create(String itemId, BigDecimal quantity, String skuId, EntryMethodEnum entryMethod)
  {
    logger.trace("OrderItemFactoryImpl::create");

    logger.trace("call itemservice");
    CatalogItem item = itemService.getItem(itemId);

    logger.trace("create orderItemId");
    var orderItemId = this.stringIdGenerator.generateId();

    logger.trace("build orderItem");
    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(item)
            .quantity(Objects.requireNonNull(quantity))
            .unitPrice(item.getUnitPrice())
            .entryData(skuId)
            .entryMethod(Objects.requireNonNull(entryMethod))
            .build();

    logger.trace("OrderItemFactoryImpl::create return orderItem");
    return orderItem;
  }
}
