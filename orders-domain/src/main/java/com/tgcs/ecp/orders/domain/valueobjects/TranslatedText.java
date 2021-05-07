package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Objects;

public final class TranslatedText
{
  private final String languageCode;
  private final String text;

  private TranslatedText(Builder builder)
  {
    languageCode = builder.languageCode;
    text = builder.text;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public String getLanguageCode()
  {
    return languageCode;
  }

  public String getText()
  {
    return text;
  }


  public static final class Builder
  {
    private String languageCode;
    private String text;

    private Builder()
    {
      this.languageCode = "";
      this.text = "";
    }

    public Builder languageCode(String languageCode)
    {
      if (Objects.isNull(languageCode))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.languageCode = languageCode;
        return this;
      }
    }

    public Builder text(String text)
    {
      if (Objects.isNull(text))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.text = text;
        return this;
      }
    }

    public TranslatedText build()
    {
      return new TranslatedText(this);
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
    TranslatedText text = (TranslatedText) o;

    return Objects.equals(this.languageCode, text.languageCode) &&
           Objects.equals(this.text, text.text);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(languageCode, text);
  }


}
