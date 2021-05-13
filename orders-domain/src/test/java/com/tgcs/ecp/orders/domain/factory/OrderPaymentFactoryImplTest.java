package com.tgcs.ecp.orders.domain.factory;


import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslationText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Arrays;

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
    var paymentId = new OrderPaymentId("123");

    var tender = Tender.newBuilder()
            .tenderId(new TenderId("456"))
            .currencyCode("EUR")
            .description(NLSText.newBuilder()
                    .translations(Arrays.asList(new TranslationText("en", "System generated tender")))
                    .build())
            .build();

    when(stringIdGenerator.generateId()).thenReturn("123");
    when(tenderService.getTender("456")).thenReturn(tender);

    var payment = factory.create("456", BigDecimal.TEN);

    assertNotNull(payment);
    assertEquals(paymentId, payment.getId());

  }


}
