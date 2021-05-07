package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class NLSText
{
  private final List<TranslatedText> translations;

  private NLSText(Builder builder)
  {
    translations = builder.translations;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public List<TranslatedText> getTranslations()
  {
    return Collections.unmodifiableList(translations);
  }

  public NLSText addTranslation(String languageCode, String text)
  {
    if (languageCode != null && text != null)
    {
      var list = this.translations;

      list.stream()
          .filter(t -> t.getLanguageCode().equals(languageCode))
          .findFirst()
          .ifPresent(this.translations::remove);
      list.add(TranslatedText.newBuilder().languageCode(languageCode).text(text).build());

      return NLSText.newBuilder().translations(list).build();
    }
    else
    {
      throw new IllegalArgumentException();
    }
  }

  /**
   * Utility method to return the translated text for a provided locale.
   *
   * @param locale The language for which we want to find the translated text
   * @return The translated text for the provided language code.
   * @throws IllegalArgumentException If no translation exists.
   */
  public String getText(String locale)
  {
    var translatedText = this.translations.stream()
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
      // .orElseThrow(() -> new IllegalArgumentException("translation not present."));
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

  public static final class Builder
  {
    private List<TranslatedText> translations;

    private Builder()
    {
      this.translations = new ArrayList<>();
    }

    public Builder translations(List<TranslatedText> translations)
    {
      if (Objects.isNull(translations))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.translations = translations;
        return this;
      }
    }

    public NLSText build()
    {
      return new NLSText(this);
    }
  }


}
