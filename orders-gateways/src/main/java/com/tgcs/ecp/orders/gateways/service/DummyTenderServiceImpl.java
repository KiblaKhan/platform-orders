package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslationText;

import java.util.Arrays;

public class DummyTenderServiceImpl implements TenderService
{

  @Override
  public Tender getTender(String tenderId)
  {
    if (tenderId.equals("999"))
    {
      throw new RuntimeException("Tender not found!");
    }

    return Tender.newBuilder()
            .tenderId(new TenderId(tenderId))
            .currencyCode("EUR")
            .description(NLSText.newBuilder().translations(Arrays.asList(new TranslationText("en", "System Generated Tender"))).build())
            .build();
  }
}
