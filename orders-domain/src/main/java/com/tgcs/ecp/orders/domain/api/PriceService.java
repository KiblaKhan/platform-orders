package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

public interface PriceService
{
  CurrencyAmount getUnitPrice(String catalogId, String itemId);
}
