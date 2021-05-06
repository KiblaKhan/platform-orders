package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NLSText
{
  private List<TranslatedText> translations;

  private static final String runtimeException = "Cannot set a field with a null object.";

  public NLSText()
  {
    this.translations = new ArrayList<>();
  }

  public List<TranslatedText> getTranslations()
  {
    return translations;
  }

  public NLSText setTranslations(List<TranslatedText> translations)
  {
    if (translations != null)
    {
      this.translations = translations;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeException);
    }
  }

  public NLSText addTranslation(String languageCode, String text)
  {
    if (languageCode != null && text != null)
    {
      this.translations.stream()
              .filter(t -> t.getLanguageCode().equals(languageCode))
              .findFirst()
              .ifPresent(i -> {
                this.translations.remove(i);
              });

      this.translations.add(new TranslatedText().setLanguageCode(languageCode).setText(text));
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeException);
    }
  }

  /**
   * Utility method to return the translated text for a provided locale.
   *
   * @param locale The language for which we want to find the translated text
   * @return The translated text for the provided language code.
   * @exception RuntimeException If no translation exists.
   */
  public String getText(String locale)
  {
    var translatedText =  this.translations.stream()
            .filter(x -> x.getLanguageCode().equals(locale))
            .findFirst();

    if (translatedText.isPresent())
    {
      return translatedText.get().getText();
    }
    else
    {
      return this.translations.stream()
              .filter(x -> x.getLanguageCode().equals("default"))
              .findFirst().map(TranslatedText::getText)
              .orElseGet(() -> "");
      // TODO should we throw an error or return empty string?
      // .orElseThrow(() -> new RuntimeException("translation not present."));
    }
  }

  @Override
  public boolean equals(Object o)
  {
    if (this == o)
    {
      return true;
    }
    if (o == null || getClass() != o.getClass())
    {
      return false;
    }
    NLSText nls = (NLSText) o;

    return Objects.equals(this.translations, nls.translations);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(translations);
  }

}
