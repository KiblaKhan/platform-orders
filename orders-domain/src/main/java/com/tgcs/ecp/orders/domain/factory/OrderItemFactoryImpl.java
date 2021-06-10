package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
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
    return create(itemId, BigDecimal.ONE);
  }

  @Override
  public OrderItem create(String itemId, BigDecimal quantity)
  {
    CatalogItem item = itemService.getItem(itemId);
    var orderItemId = this.stringIdGenerator.generateId();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(item)
            .quantity(Objects.requireNonNull(quantity))
            .unitPrice(item.getUnitPrice())
            .build();

    return orderItem;
  }
}
