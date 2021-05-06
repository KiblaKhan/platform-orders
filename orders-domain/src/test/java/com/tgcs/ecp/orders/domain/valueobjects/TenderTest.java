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
    NLSText tenderDescription = new NLSText()
            .setTranslations(Arrays.asList(
                    new TranslatedText()
                            .setLanguageCode(languageCode)
                            .setText(singleTenderDescription)
            ));
    String currencyCode = "USD";
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var tender = new Tender();

    assertNotNull(tender);
    assertEquals("", tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals("", tender.getCurrencyCode());
    assertEquals(HashMap.class, tender.getAttributes().getClass());

    tender.setTenderId(tenderId)
            .setDescription(tenderDescription)
            .setCurrencyCode(currencyCode)
            .setAttributes(attributes);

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
    var tender1 = new Tender();
    var tender2 = new Tender();

    assertTrue(tender1.equals(tender2));

    tender2.setTenderId("123");

    assertFalse(tender1.equals(tender2));
    assertFalse(tender1.equals(null));
    assertNotEquals(tender1.hashCode(), tender2.hashCode());
  }

  @Test
  public void tenderExceptionTest()
  {
    var tender = new Tender();

    assertThrows(IllegalArgumentException.class, () -> tender.setTenderId(null));
    assertThrows(IllegalArgumentException.class, () -> tender.setDescription(null));
    assertThrows(IllegalArgumentException.class, () -> tender.setCurrencyCode(null));
    assertThrows(IllegalArgumentException.class, () -> tender.setAttributes(null));
  }
}
