package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.domain.common.valueobjects.TranslationText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class TenderTest
{
  @Test
  public void tenderTest()
  {
    String tenderId = "123";
    String locale = "it";
    String singleTenderDescription = "Italian Lira";

    Map<String, TranslationText> tenderDescriptions = new HashMap<>();
    tenderDescriptions.put(locale, TranslationText.newBuilder().locale(locale).text(singleTenderDescription).build());
    MultilingualText tenderDescription = MultilingualText.newBuilder().translations(tenderDescriptions).build();

    String currencyCode = "USD";
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");

    var tender = Tender.newBuilder().build();

    assertNotNull(tender);
    assertNull(tender.getTenderId());
    assertEquals(MultilingualText.class, tender.getDescription().getClass());
    assertEquals("", tender.getCurrencyCode());
    assertNotNull(tender.getAttributes());

    tender = Tender.newBuilder()
        .tenderId(tenderId)
        .description(tenderDescription)
        .currencyCode(currencyCode)
        .attributes(attributes)
        .build();

    assertNotNull(tender);
    assertEquals(tenderId, tender.getTenderId().toString());
    assertEquals(MultilingualText.class, tender.getDescription().getClass());
    assertEquals(singleTenderDescription, tender.getDescription().getText(locale));
    assertEquals(currencyCode, tender.getCurrencyCode());
    assertNotNull(tender.getAttributes());
    assertEquals(attributes, tender.getAttributes());
  }

  @Test
  public void tenderEqualsTest()
  {
    var tenderId = "123";
    var tender1 = Tender.newBuilder().build();
    var tender2 = Tender.newBuilder().build();

    assertTrue(tender1.equals(tender2));

    tender2 = Tender.newBuilder()
        .tenderId(tenderId)
        .build();

    assertFalse(tender1.equals(tender2));
    assertFalse(tender1.equals(null));
    assertNotEquals(tender1.hashCode(), tender2.hashCode());
  }

  @Test
  public void tenderExceptionTest()
  {
    assertThrows(NullPointerException.class, () -> Tender.newBuilder().tenderId(null).build());
    assertThrows(NullPointerException.class, () -> Tender.newBuilder().description(null).build());
    assertThrows(NullPointerException.class, () -> Tender.newBuilder().currencyCode(null).build());
    assertThrows(NullPointerException.class, () -> Tender.newBuilder().attributes(null).build());
  }
}
