package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.HashMap;

public class Tender
{
  private String tenderId;
  private NLSText description;
  private String currencyCode;
  private HashMap<String, Object> attributes;

  public Tender()
  {
    this.tenderId = "";
    this.description = new NLSText();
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

  public NLSText getDescription()
  {
    return description;
  }

  public Tender setDescription(NLSText description)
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
