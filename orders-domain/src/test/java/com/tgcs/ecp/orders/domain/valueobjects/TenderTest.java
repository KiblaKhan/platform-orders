package com.tgcs.ecp.orders.domain.valueobjects;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class TenderTest
{
  @Test
  public void tenderTest()
  {
    String tenderId = "123";
    String languageCode = "it";
    String singleTenderDescription = "Italian Lira";
    NLSText tenderDescription = NLSText.newBuilder().translations(Arrays.asList(
            TranslatedText.newBuilder().languageCode(languageCode).text(singleTenderDescription).build())).build();
    String currencyCode = "USD";
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var tender = Tender.newBuilder().build();

    assertNotNull(tender);
    assertEquals("", tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals("", tender.getCurrencyCode());
    assertEquals(HashMap.class, tender.getAttributes().getClass());

    tender = Tender.newBuilder()
            .tenderId(tenderId)
            .description(tenderDescription)
            .currencyCode(currencyCode)
            .attributes(attributes)
            .build();

    assertNotNull(tender);
    assertEquals(tenderId, tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals(singleTenderDescription, tender.getDescription().getText(languageCode));
    assertEquals(currencyCode, tender.getCurrencyCode());
    assertNotNull(tender.getAttributes());
    assertEquals(attributes, tender.getAttributes());
  }

  @Test
  public void tenderEqualsTest()
  {
    var tender1 = Tender.newBuilder().build();
    var tender2 = Tender.newBuilder().build();

    assertTrue(tender1.equals(tender2));

    tender2 = Tender.newBuilder()
            .tenderId("123")
            .build();

    assertFalse(tender1.equals(tender2));
    assertFalse(tender1.equals(null));
    assertNotEquals(tender1.hashCode(), tender2.hashCode());
  }

  @Test
  public void tenderExceptionTest()
  {
    assertThrows(IllegalArgumentException.class, () -> Tender.newBuilder().tenderId(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tender.newBuilder().description(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tender.newBuilder().currencyCode(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tender.newBuilder().attributes(null).build());
  }
}
