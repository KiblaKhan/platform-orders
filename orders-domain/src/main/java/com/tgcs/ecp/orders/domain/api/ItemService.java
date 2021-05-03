package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;

public interface ItemService
{
  CatalogItem getItem(String catalogId, String itemId);
}
