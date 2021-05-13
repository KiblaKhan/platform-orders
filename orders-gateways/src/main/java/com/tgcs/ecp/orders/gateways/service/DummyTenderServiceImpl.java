package com.tgcs.ecp.orders.gateways.service;

import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslationText;
import com.tgcs.ecp.orders.repository.TenderRepository;

import java.util.Arrays;

public class DummyTenderServiceImpl implements TenderService
{
  private final TenderRepository tenderRepository;

  public DummyTenderServiceImpl(TenderRepository tenderRepository)
  {
    this.tenderRepository = tenderRepository;
  }

  @Override
  public Tender getTender(String tenderId)
  {
    return tenderRepository.findById(new TenderId(tenderId))
            .orElseGet(() -> {
              if (!tenderId.equals("999"))
              {
                var tender = Tender.newBuilder()
                        .tenderId(new TenderId(tenderId))
                        .currencyCode("EUR")
                        .description(NLSText.newBuilder().translations(Arrays.asList(new TranslationText("en", "System Generated Tender"))).build())
                        .build();

                return tenderRepository.save(tender);
              }
              else
              {
                throw new RuntimeException("Tender not found!");
              }
            });
  }
}
