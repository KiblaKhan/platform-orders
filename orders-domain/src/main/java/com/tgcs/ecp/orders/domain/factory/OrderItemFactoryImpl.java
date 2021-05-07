package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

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

  public OrderItem create(String catalogId, String itemId)
  {
    CatalogItem item = itemService.getItem(catalogId, itemId);
    CurrencyAmount amount = priceService.getUnitPrice(catalogId, itemId);
    OrderItemId orderItemId = new OrderItemId(this.stringIdGenerator.generateId());

    OrderItem orderItem = new OrderItem(orderItemId);
    orderItem.setItem(item);
    orderItem.setUnitPrice(amount);

    return orderItem;
  }
}
