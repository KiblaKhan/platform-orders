package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class NLSText
{
  private final List<TranslationText> translations;

  private static final String LOCALE_DEFAULT = "default";

  private NLSText(Builder builder)
  {
    translations = builder.translations;
  }

  public static Builder newBuilder(String text)
  {
    Objects.requireNonNull(text);

    ArrayList<TranslationText> texts = new ArrayList<TranslationText>()
    {
      {
        add(TranslationText.newBuilder().locale(LOCALE_DEFAULT).text(text).build());
      }
    };

    return new Builder().translations(texts);
  }

  public static Builder newBuilder()
  {
    ArrayList<TranslationText> texts = new ArrayList<TranslationText>()
    {
      {
        add(TranslationText.newBuilder().locale(LOCALE_DEFAULT).text("").build());
      }
    };

    return new Builder().translations(texts);
  }

  public List<TranslationText> getTranslations()
  {
    return Collections.unmodifiableList(translations);
  }

  public NLSText addTranslation(String locale, String text)
  {
    Objects.requireNonNull(locale);
    Objects.requireNonNull(text);

    var list = this.translations;

    list.stream()
        .filter(t -> t.getLocale().equals(locale))
        .findFirst()
        .ifPresent(this.translations::remove);
    list.add(TranslationText.newBuilder().locale(locale).text(text).build());

    return NLSText.newBuilder().translations(list).build();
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
    var translatedText = this.translations.stream()
        .filter(x -> x.getLocale().equals(locale))
        .findFirst();

    if (translatedText.isPresent())
    {
      return translatedText.get().getText();
    }
    else
    {
      return this.translations.stream()
          .filter(x -> x.getLocale().equals(LOCALE_DEFAULT))
          .findFirst().map(TranslationText::getText)
          .orElse("");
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
    private List<TranslationText> translations;

    private Builder()
    {
      this.translations = new ArrayList<>();
    }

    public Builder translations(List<TranslationText> translations)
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
