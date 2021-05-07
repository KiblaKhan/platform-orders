package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class UnitOfMeasureTest
{
  @Test
  public void unitOfMeasureTest()
  {
    var uom = UnitOfMeasure.newBuilder().build();
    var nls = NLSText.newBuilder().build();

    assertNotNull(uom);
    assertEquals("", uom.getUom());
    assertEquals(nls, uom.getDescription());

    String italianUom = "KG";
    String italianLanguageCode = "it";
    String italianText = "Chilogrammi";

    nls.addTranslation(italianLanguageCode, italianText);

    uom = UnitOfMeasure.newBuilder().uom(italianUom).description(nls).build();

    assertNotNull(uom);
    assertEquals(italianUom, uom.getUom());
    assertEquals(italianText, uom.getDescription().getText(italianLanguageCode));
  }

  @Test
  public void uomEqualsTest()
  {
    var uom1 = UnitOfMeasure.newBuilder().build();
    var uom2 = UnitOfMeasure.newBuilder().build();

    assertTrue(uom1.equals(uom2));

    uom2 = UnitOfMeasure.newBuilder().uom("PIECE").build();

    assertFalse(uom1.equals(uom2));

    assertFalse(uom1.equals(null));
    assertNotEquals(uom1.hashCode(), uom2.hashCode());
  }

  @Test
  public void uomExceptionTest()
  {
    assertThrows(IllegalArgumentException.class, () -> UnitOfMeasure.newBuilder().uom(null).build());
    assertThrows(IllegalArgumentException.class, () -> UnitOfMeasure.newBuilder().description(null).build());
  }

}
