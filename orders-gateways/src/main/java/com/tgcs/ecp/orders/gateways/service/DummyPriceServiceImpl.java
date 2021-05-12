package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.Currency;

public class DummyPriceServiceImpl implements PriceService
{
  @Override
  public CurrencyAmount getUnitPrice(String itemId)
  {
    Currency eur = Currency.getInstance("EUR");

    return new CurrencyAmount(eur, BigDecimal.ONE);
  }
}
