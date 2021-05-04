package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.Currency;

public class DummyPriceServiceImpl implements PriceService
{
  @Override
  public CurrencyAmount getUnitPrice(String catalogId, String itemId)
  {
    Currency eur = Currency.getInstance("EUR");

    CurrencyAmount amount = new CurrencyAmount();
    amount.setAmount(new BigDecimal(1));
    amount.setCurrency(eur);

    return amount;
  }
}
