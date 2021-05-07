package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;

public class DummyItemServiceImpl implements ItemService
{
  @Override
  public CatalogItem getItem(String catalogId, String itemId)
  {
    if (itemId.equals("999"))
    {
      throw new RuntimeException("Item not found!");
    }

    NLSText text = NLSText.newBuilder().build();
    text.addTranslation("en", "Item" + itemId);


    return CatalogItem.newBuilder()
            .catalogId(catalogId)
            .itemId(itemId)
            .description(text)
            .build();
  }
}
