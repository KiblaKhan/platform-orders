package com.tgcs.ecp.orders.application;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

import java.util.UUID;

public class OrderItemFactoryImpl implements OrderItemFactory
{
  private final ItemService itemService;
  private final PriceService priceService;

  public OrderItemFactoryImpl(ItemService itemService, PriceService priceService)
  {
    this.itemService = itemService;
    this.priceService = priceService;
  }

  public OrderItem create(String catalogId, String itemId)
  {
    try
    {
      OrderItemId orderItemId = new OrderItemId(UUID.randomUUID().toString());

      OrderItem orderItem = new OrderItem(orderItemId);

      CatalogItem item = itemService.getItem(catalogId, itemId);
      orderItem.setItem(item);

      CurrencyAmount amount = priceService.getUnitPrice(catalogId, itemId);
      orderItem.setUnitPrice(amount);

      return orderItem;
    } catch (Exception ex)
    {
      throw ex;
    }
  }
}
