package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;

import java.util.ArrayList;
import java.util.List;

public class DummyItemServiceImpl implements ItemService
{
  @Override
  public CatalogItem getItem(String catalogId, String itemId)
  {
    if (itemId.equals("999"))
    {
      throw new RuntimeException("Item not found!");
    }

    NLSText text = new NLSText();
    text.setLanguageCode("en");
    text.setText("Item " + itemId);

    List<NLSText> descriptions = new ArrayList<>();
    descriptions.add(text);

    CatalogItem item = new CatalogItem();
    item.setCatalogId(catalogId);
    item.setItemId(itemId);
    item.setDescription(descriptions);

    return item;
  }
}
