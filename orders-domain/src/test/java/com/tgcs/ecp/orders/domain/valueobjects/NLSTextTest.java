package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class NLSTextTest
{
  @Test
  public void nlsTextTest()
  {
    String italianLocale = "it";
    String italianText = "mamma mia";
    String italianTextAlternative = "pizza margherita";
    String englishLocale = "en";
    String englishText = "my mother";
    String frenchLocale = "fr";
    String frenchText = "ma mère";
    String defaultLocale = "default";
    String defaultText = "default text";
    String unsupportedLocale = "klingon";

    var italianLocalizedTest = TranslationText.newBuilder().locale(italianLocale).text(italianText).build();
    var englishLocalizedTest = TranslationText.newBuilder().locale(englishLocale).text(englishText).build();
    var defaultLocalizedText =  TranslationText.newBuilder().locale(defaultLocale).text(defaultText).build();

    var nlsText = NLSText.newBuilder().build();

    Map<String, TranslationText> texts = new HashMap<>();
    texts.put(italianLocale, italianLocalizedTest);
    texts.put(englishLocale, englishLocalizedTest);
    texts.put(defaultLocale, defaultLocalizedText);

    assertNotNull(nlsText);
    nlsText = NLSText.newBuilder().translations(texts).build();
    assertEquals(texts, nlsText.getTranslations());
    nlsText.addTranslation(frenchLocale, frenchText);

    assertNotNull(nlsText);
    assertEquals(italianText, nlsText.getText(italianLocale));
    assertEquals(englishText, nlsText.getText(englishLocale));
    assertEquals(frenchText, nlsText.getText(frenchLocale));

    nlsText.addTranslation(italianLocale, italianTextAlternative);
    assertNotNull(nlsText);
    assertEquals(italianTextAlternative, nlsText.getText(italianLocale));
    assertEquals(defaultText, nlsText.getText(unsupportedLocale));
  }

  @Test
  public void nlsEqualsTest()
  {
    var nls1 = NLSText.newBuilder().build();
    var nls2 = NLSText.newBuilder().build();

    assertTrue(nls1.equals(nls1));
    assertTrue(nls1.equals(nls2));
    nls2.addTranslation("it", "ciao");

    assertFalse(nls1.equals(nls2));
    assertFalse(nls1.equals(null));
    assertNotEquals(nls1.hashCode(), nls2.hashCode());

    var nls3 = NLSText.newBuilder("ciao").build();
    var nls4 = NLSText.newBuilder("ciao").build();
    assertTrue(nls3.equals(nls4));
  }

  @Test
  public void nlsExceptionTest()
  {
    var nls = NLSText.newBuilder().build();

    assertThrows(NullPointerException.class, () -> NLSText.newBuilder().translations(null).build());
    assertThrows(NullPointerException.class, () -> nls.addTranslation(null, ""));
    assertThrows(NullPointerException.class, () -> nls.addTranslation("", null));
    assertThrows(NullPointerException.class, () -> nls.addTranslation(null, null));
  }
}
