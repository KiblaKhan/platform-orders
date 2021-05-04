package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.ArrayList;
import java.util.List;

public class NLSText
{
  private List<TranslatedText> translations;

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
    this.translations = translations;
    return this;
  }

  public NLSText addTranslation(String languageCode, String text)
  {
    this.translations.add(new TranslatedText().setLanguageCode(languageCode).setText(text));
    return this;
  }

  public String getText(String languageCode)
  {
    var translatedText =  this.translations.stream()
            .filter(x -> x.getLanguageCode().equalsIgnoreCase(languageCode))
            .findAny();

    if (translatedText.isPresent())
    {
      return translatedText.get().getText();
    }
    else
    {
      return this.translations.stream()
              .filter(x -> x.getLanguageCode().equalsIgnoreCase("default"))
              .findFirst().get().getText();
    }
  }

}
