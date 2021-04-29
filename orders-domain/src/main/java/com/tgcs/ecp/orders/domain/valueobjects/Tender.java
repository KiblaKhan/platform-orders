package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.HashMap;
import java.util.List;

public class Tender
{
  private String tenderId;
  private List<NLSText> description;
  private String currencyCode;
  private HashMap<String, Object> attributes;

  public Tender()
  {
    this.tenderId = "";
    this.description = List.of(new NLSText());
    this.currencyCode = "";
    this.attributes = new HashMap<>();
  }

  public String getTenderId()
  {
    return tenderId;
  }

  public Tender setTenderId(String tenderId)
  {
    this.tenderId = tenderId;
    return this;
  }

  public List<NLSText> getDescription()
  {
    return description;
  }

  public Tender setDescription(List<NLSText> description)
  {
    this.description = description;
    return this;
  }

  public String getCurrencyCode()
  {
    return currencyCode;
  }

  public Tender setCurrencyCode(String currencyCode)
  {
    this.currencyCode = currencyCode;
    return this;
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Tender setAttributes(HashMap<String, Object> attributes)
  {
    this.attributes = attributes;
    return this;
  }
}
