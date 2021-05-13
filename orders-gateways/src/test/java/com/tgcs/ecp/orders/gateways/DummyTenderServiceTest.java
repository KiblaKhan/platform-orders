package com.tgcs.ecp.orders.gateways;

import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslationText;
import com.tgcs.ecp.orders.repository.TenderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
@MockBean(StringIdGenerator.class)
public class DummyTenderServiceTest
{
  @Autowired
  TenderService tenderService;

  @MockBean
  TenderRepository tenderRepository;

  @Test
  public void getTenderTest()
  {
    when(tenderRepository.findById(new TenderId("123")))
            .thenReturn(Optional.of(
                    Tender.newBuilder()
                            .tenderId(new TenderId("123"))
                            .currencyCode("EUR")
                            .description(NLSText.newBuilder()
                                    .translations(Arrays.asList(new TranslationText("en", "System generated tender")))
                                    .build())
                            .build()));

    var tender = tenderService.getTender("123");

    assertNotNull(tender);
    assertEquals("123", tender.getTenderId().getValue());
  }

  @Test
  public void getTenderExceptionTest()
  {
    when(tenderRepository.findById(any())).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> tenderService.getTender("999"));
  }

  @Test
  public void getFakeTenderTest()
  {
    var tender = Tender.newBuilder()
            .tenderId(new TenderId("123"))
            .currencyCode("EUR")
            .description(NLSText.newBuilder().translations(Arrays.asList(new TranslationText("en", "System Generated Tender"))).build())
            .build();

    when(tenderRepository.save(tender)).thenReturn(tender);

    tenderService.getTender("123");
    assertNotNull(tender);
    assertEquals("123", tender.getTenderId().getValue());
  }


}
