package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class NLSText
{
  private final Map<String, TranslationText> translations;

  private static final String LOCALE_DEFAULT = "default";

  private NLSText(Builder builder)
  {
    translations = builder.translations;
  }

  public static Builder newBuilder(String defaultLocaleText)
  {
    Objects.requireNonNull(defaultLocaleText);

    Map<String, TranslationText> texts = new HashMap<>();
    texts.put(LOCALE_DEFAULT, TranslationText.newBuilder().locale(LOCALE_DEFAULT).text(defaultLocaleText).build());

    return new Builder().translations(texts);
  }

  public static Builder newBuilder()
  {
    return newBuilder("");
  }

  public Map<String, TranslationText> getTranslations()
  {
    return Collections.unmodifiableMap(translations);
  }

  public NLSText addTranslation(String locale, String text)
  {
    Objects.requireNonNull(locale);
    Objects.requireNonNull(text);

    translations.put(locale, TranslationText.newBuilder().locale(locale).text(text).build());

    return NLSText.newBuilder().translations(translations).build();
  }

  /**
   * Utility method to return the translated text for a provided locale.
   *
   * @param locale The locale for which we want to find the translated text
   * @return The translated text for the provided locale.
   * @throws IllegalArgumentException If no translation exists.
   */
  public String getText(String locale)
  {
    if (translations.containsKey(locale))
    {
      return translations.get(locale).getText();
    }
    else
    {
      if (translations.containsKey(LOCALE_DEFAULT))
      {
        return translations.get(LOCALE_DEFAULT).getText();
      }
      else
      {
        return "";
      }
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
    private Map<String, TranslationText> translations;

    private Builder()
    {
      this.translations = new HashMap<>();
    }

    public Builder translations(Map<String, TranslationText> translations)
    {
      this.translations = Objects.requireNonNull(translations);
      return this;
    }

    public NLSText build()
    {
      return new NLSText(this);
    }
  }
}
