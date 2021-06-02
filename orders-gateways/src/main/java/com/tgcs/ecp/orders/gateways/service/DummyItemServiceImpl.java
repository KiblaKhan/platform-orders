package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;

import java.util.UUID;

public class DummyItemServiceImpl implements ItemService
{
  @Override
  public CatalogItem getItem(String itemId)
  {
    if (itemId.equals("999"))
    {
      throw new RuntimeException("Item not found!");
    }

    NLSText text = NLSText.newBuilder().build();
    text.addTranslation("en", "Item" + itemId);


    return CatalogItem.newBuilder()
            .catalogId(UUID.randomUUID().toString())
            .itemId(itemId)
            .description(text)
            .build();
  }
}
