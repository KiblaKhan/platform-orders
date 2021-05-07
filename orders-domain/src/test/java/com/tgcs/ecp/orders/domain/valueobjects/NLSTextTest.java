package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class NLSTextTest
{
  @Test
  public void nlsTextTest()
  {
    String italianLanguageCode = "it";
    String italianText = "mamma mia";
    String italianTextAlternative = "pizza margherita";
    String englishLanguageCode = "en";
    String englishText = "my mother";
    String frenchLanguageCode = "fr";
    String frenchText = "ma mère";
    String defaultLanguageCode = "default";
    String defaultText = "default text";
    String unsupportedLanguageCode = "klingon";

    var italianLocalizedTest = TranslatedText.newBuilder().languageCode(italianLanguageCode).text(italianText).build();
    var englishLocalizedTest = TranslatedText.newBuilder().languageCode(englishLanguageCode).text(englishText).build();
    var defaultLocalizedText =  TranslatedText.newBuilder().languageCode(defaultLanguageCode).text(defaultText).build();

    var nlsText = NLSText.newBuilder().build();

    var list = new ArrayList<TranslatedText>();
    list.add(italianLocalizedTest);
    list.add(englishLocalizedTest);
    list.add(defaultLocalizedText);

    assertNotNull(nlsText);
    nlsText = NLSText.newBuilder().translations(list).build();
    assertEquals(list, nlsText.getTranslations());
    nlsText.addTranslation(frenchLanguageCode, frenchText);

    assertNotNull(nlsText);
    assertEquals(italianText, nlsText.getText(italianLanguageCode));
    assertEquals(englishText, nlsText.getText(englishLanguageCode));
    assertEquals(frenchText, nlsText.getText(frenchLanguageCode));

    nlsText.addTranslation(italianLanguageCode, italianTextAlternative);
    assertNotNull(nlsText);
    assertEquals(italianTextAlternative, nlsText.getText(italianLanguageCode));
    assertEquals(defaultText, nlsText.getText(unsupportedLanguageCode));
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
  }

  @Test
  public void nlsExceptionTest()
  {
    var nls = NLSText.newBuilder().build();

    assertThrows(IllegalArgumentException.class, () -> NLSText.newBuilder().translations(null).build());
    assertThrows(IllegalArgumentException.class, () -> nls.addTranslation(null, ""));
    assertThrows(IllegalArgumentException.class, () -> nls.addTranslation("", null));
    assertThrows(IllegalArgumentException.class, () -> nls.addTranslation(null, null));
  }
}
