package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.items.domain.aggregate.CatalogItem;

public interface ItemService
{
  CatalogItem getItem(String itemIdentifier);
}
