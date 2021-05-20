package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public class OrderPaymentFactoryImpl implements OrderPaymentFactory
{
  private final StringIdGenerator stringIdGenerator;
  private final TenderService tenderService;

  public OrderPaymentFactoryImpl(StringIdGenerator stringIdGenerator, TenderService tenderService)
  {
    this.stringIdGenerator = stringIdGenerator;
    this.tenderService = tenderService;
  }

  @Override
  public OrderPayment create(String tenderId, BigDecimal authorizedAmount)
  {
    Tender tender = tenderService.getTender(Objects.requireNonNull(tenderId));

    return OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId(stringIdGenerator.generateId()))
            .tender(Objects.requireNonNull(tender))
            .authorizedAmount(new CurrencyAmount(Currency.getInstance(tender.getCurrencyCode()), Objects.requireNonNull(authorizedAmount)))
            .build();
  }
}
