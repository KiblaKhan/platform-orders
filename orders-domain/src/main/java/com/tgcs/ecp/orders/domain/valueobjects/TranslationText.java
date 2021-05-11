package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Objects;

public final class TranslationText
{
  private final String locale;
  private final String text;

  private TranslationText(Builder builder)
  {
    locale = builder.locale;
    text = builder.text;
  }

  public TranslationText(String locale, String text)
  {
    this.locale = Objects.requireNonNull(locale);
    this.text = Objects.requireNonNull(text);
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public String getLocale()
  {
    return locale;
  }

  public String getText()
  {
    return text;
  }


  public static final class Builder
  {
    private String locale;
    private String text;

    private Builder()
    {
      this.locale = "";
      this.text = "";
    }

    public Builder locale(String locale)
    {
      this.locale = Objects.requireNonNull(locale);
      return this;
    }

    public Builder text(String text)
    {
      this.text = Objects.requireNonNull(text);
      return this;
    }

    public TranslationText build()
    {
      return new TranslationText(this);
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
    TranslationText text = (TranslationText) o;

    return Objects.equals(this.locale, text.locale) &&
           Objects.equals(this.text, text.text);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(locale, text);
  }


}
