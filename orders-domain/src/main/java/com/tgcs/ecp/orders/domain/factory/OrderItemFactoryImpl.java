package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public class OrderItemFactoryImpl implements OrderItemFactory
{
  private static final Logger logger = LoggerFactory.getLogger(OrderItemFactoryImpl.class);

  private final StringIdGenerator stringIdGenerator;

  public OrderItemFactoryImpl(StringIdGenerator stringIdGenerator)
  {
    this.stringIdGenerator = stringIdGenerator;
  }

  @Override
  public OrderItem create(CatalogItem item, BigDecimal quantity, String skuId, EntryMethodEnum entryMethod,
                          Currency currency, OrderItemInputAttributes inputAttributes)
  {
    var orderItemId = this.stringIdGenerator.generateId();

    CurrencyAmount unitPrice;

    if (inputAttributes.hasInputKey(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue()))
    {
      unitPrice = inputAttributes.getCurrencyAmount(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue(), currency);
    }
    else
    {
      unitPrice = item.getUnitPrice();
    }

    return OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(item)
            .quantity(Objects.requireNonNull(quantity))
            .unitPrice(unitPrice)
            .entryData((skuId != null && !skuId.isEmpty()) ? skuId : item.getId().getValue())
            .entryMethod(Objects.requireNonNull(entryMethod))
            .currency(currency)
            .build();
  }
}
