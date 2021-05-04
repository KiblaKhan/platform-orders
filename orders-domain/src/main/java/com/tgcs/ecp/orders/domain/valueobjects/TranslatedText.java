package com.tgcs.ecp.orders.domain.valueobjects;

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
    this.languageCode = languageCode;
    return this;
  }

  public String getText()
  {
    return text;
  }

  public TranslatedText setText(String text)
  {
    this.text = text;
    return this;
  }
}
