package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class TranslationTextTest
{
  @Test
  public void translationTextEqualsTest()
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
  public void translationTextExceptionTest()
  {
    assertThrows(NullPointerException.class, () -> TranslationText.newBuilder().locale(null).build());
    assertThrows(NullPointerException.class, () -> TranslationText.newBuilder().text(null).build());
  }

  @Test
  public void translationTextCtorTest()
  {
    var ttext1 = new TranslationText("it", "ciao");

    assertNotNull(ttext1);
    assertEquals("it", ttext1.getLocale());
    assertEquals("ciao", ttext1.getText());

    assertThrows(NullPointerException.class, () -> new TranslationText(null, null));
    assertThrows(NullPointerException.class, () -> new TranslationText("", null));
    assertThrows(NullPointerException.class, () -> new TranslationText(null, ""));
  }
}
