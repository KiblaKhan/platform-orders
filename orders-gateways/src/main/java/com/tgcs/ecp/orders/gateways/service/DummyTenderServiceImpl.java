package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.text.OrdersText;

import java.util.HashMap;
import java.util.Map;

public class DummyTenderServiceImpl implements TenderService
{

  @Override
  public Tender getTender(String tenderId)
  {
    if (tenderId.equals("999"))
    {
      throw new NotFoundException(OrdersText.tenderNotFound(tenderId));
    }

    Map<String, TranslationText> defaultText = new HashMap<>();

    defaultText.put("en", new TranslationText("en", "System Generated Tender"));

    return Tender.newBuilder()
            .tenderId(tenderId)
            .currencyCode("EUR")
            .description(MultilingualText.newBuilder().translations(defaultText).build())
            .build();
  }
}
