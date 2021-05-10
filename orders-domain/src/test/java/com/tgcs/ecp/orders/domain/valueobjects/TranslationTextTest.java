package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class TranslationTextTest
{
  @Test
  public void translatedTextEqualsTest()
  {
    var ttext1 = TranslationText.newBuilder().build();
    var ttext2 = TranslationText.newBuilder().build();

    assertTrue(ttext1.equals(ttext2));
    assertTrue(ttext1.equals(ttext1));

    ttext2 = TranslationText.newBuilder().text("ciao").build();

    assertFalse(ttext1.equals(ttext2));
    assertFalse(ttext1.equals(null));
    assertNotEquals(ttext1.hashCode(), ttext2.hashCode());

  }

  @Test
  public void translatedTextExceptionTest()
  {
    assertThrows(NullPointerException.class, () -> TranslationText.newBuilder().locale(null).build());
    assertThrows(NullPointerException.class, () -> TranslationText.newBuilder().text(null).build());
  }
}
