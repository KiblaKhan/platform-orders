package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class TranslatedTextTest
{
  @Test
  public void translatedTextEqualsTest()
  {
    var ttext1 = TranslatedText.newBuilder().build();
    var ttext2 = TranslatedText.newBuilder().build();

    assertTrue(ttext1.equals(ttext2));
    assertTrue(ttext1.equals(ttext1));

    ttext2 = TranslatedText.newBuilder().text("ciao").build();

    assertFalse(ttext1.equals(ttext2));
    assertFalse(ttext1.equals(null));
    assertNotEquals(ttext1.hashCode(), ttext2.hashCode());

  }

  @Test
  public void translatedTextExceptionTest()
  {
    assertThrows(IllegalArgumentException.class, () -> TranslatedText.newBuilder().languageCode(null).build());
    assertThrows(IllegalArgumentException.class, () -> TranslatedText.newBuilder().text(null).build());
  }
}
