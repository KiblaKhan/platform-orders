package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.text.OrdersText;

import java.util.UUID;

public class DummyItemServiceImpl implements ItemService
{
  @Override
  public CatalogItem getItem(String itemId)
  {
    if (itemId.equals("999"))
    {
      throw new NotFoundException(OrdersText.itemNotFound(itemId));
    }

    MultilingualText text = MultilingualText.newBuilder().build();
    text.addTranslation("en", "Item" + itemId);


    return CatalogItem.newBuilder()
            .catalogId(UUID.randomUUID().toString())
            .itemId(itemId)
            .description(text)
            .build();
  }
}
