package com.tgcs.ecp.orders.domain.valueobjects;

public class NLSText
{
  private String languageCode;
  private String text;

  public NLSText()
  {
    this.languageCode = "";
    this.text = "";
  }

  public String getLanguageCode()
  {
    return languageCode;
  }

  public NLSText setLanguageCode(String languageCode)
  {
    this.languageCode = languageCode;
    return this;
  }

  public String getText()
  {
    return text;
  }

  public NLSText setText(String text)
  {
    this.text = text;
    return this;
  }
}
