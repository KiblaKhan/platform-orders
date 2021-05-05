package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Locale;
import java.util.Objects;

public class TranslatedText
{
  private String languageCode;
  private String text;

  public TranslatedText()
  {
    this.languageCode = "";
    this.text = "";
  }

  public String getLanguageCode()
  {
    return languageCode;
  }

  public TranslatedText setLanguageCode(String languageCode)
  {
    if (languageCode != null && !languageCode.isEmpty())
    {
      this.languageCode = languageCode.toLowerCase(Locale.ROOT);
    }
    return this;
  }

  public String getText()
  {
    return text;
  }

  public TranslatedText setText(String text)
  {
    if (text != null && !text.isEmpty())
    {
      this.text = text;
    }
    return this;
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
