package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderItemFactoryImpl implements OrderItemFactory
{
  private final StringIdGenerator stringIdGenerator;
  private final ItemService itemService;
  private final PriceService priceService;

  public OrderItemFactoryImpl(StringIdGenerator stringIdGenerator, ItemService itemService, PriceService priceService)
  {
    this.stringIdGenerator = stringIdGenerator;
    this.itemService = itemService;
    this.priceService = priceService;
  }

  public OrderItem create(String itemId)
  {
    return create(itemId, BigDecimal.ONE);
  }

  @Override
  public OrderItem create(String itemId, BigDecimal quantity)
  {
    CatalogItem item = itemService.getItem(itemId);
    CurrencyAmount amount = priceService.getUnitPrice(itemId);
    OrderItemId orderItemId = new OrderItemId(this.stringIdGenerator.generateId());

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(item)
            .quantity(Objects.requireNonNull(quantity))
            .unitPrice(amount)
            .build();

    return orderItem;
  }
}
