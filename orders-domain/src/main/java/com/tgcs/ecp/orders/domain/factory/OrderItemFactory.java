package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;

import java.math.BigDecimal;
import java.util.Currency;

public interface OrderItemFactory
{
  OrderItem create(CatalogItem item, BigDecimal quantity, String skuId, EntryMethodEnum entryMethod,
                   Currency currency, OrderItemInputAttributes inputAttributes);
}
