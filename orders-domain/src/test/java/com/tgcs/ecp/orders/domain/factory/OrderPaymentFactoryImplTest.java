package com.tgcs.ecp.orders.domain.factory;


import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {OrderPaymentFactoryImpl.class})
public class OrderPaymentFactoryImplTest
{
  @MockBean
  private StringIdGenerator stringIdGenerator;

  @MockBean
  private TenderService tenderService;

  @Autowired
  private OrderPaymentFactoryImpl factory;

  @Test
  public void createPaymentTest()
  {
    var paymentId = "123";
    var tenderId = "456";
    var amount = BigDecimal.TEN;
    var enLocale = "en";
    var enText = "System generated tender";
    Map<String, TranslationText> translationsMap = new HashMap<>();
    var localizedText = TranslationText.newBuilder().locale(enLocale).text(enText).build();
    translationsMap.put(enLocale, localizedText);

    var tender = Tender.newBuilder()
            .tenderId(tenderId)
            .currencyCode("EUR")
            .description(MultilingualText.newBuilder()
                    .translations(translationsMap)
                    .build())
            .build();

    when(stringIdGenerator.generateId()).thenReturn(paymentId);
    when(tenderService.getTender(tenderId)).thenReturn(tender);

    var payment = factory.create(tenderId, amount);

    assertNotNull(payment);
    assertEquals(paymentId, payment.getId().toString());
    assertEquals(tenderId, payment.getTender().getTenderId().toString());
    assertEquals(enText, payment.getTender().getDescription().getText(enLocale));
    assertEquals(amount, payment.getAuthorizedAmount().getAmount());

  }


}
