package com.tgcs.ecp.orders.domain.api;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;

public interface PriceService
{
  CurrencyAmount getUnitPrice(String itemId);
}
