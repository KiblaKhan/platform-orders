package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.HashMap;
import java.util.Objects;

public class Tender
{
  private String tenderId;
  private NLSText description;
  private String currencyCode;
  private HashMap<String, Object> attributes;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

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
    if (tenderId != null)
    {
      this.tenderId = tenderId;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public NLSText getDescription()
  {
    return description;
  }

  public Tender setDescription(NLSText description)
  {
    if (description != null)
    {
      this.description = description;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public String getCurrencyCode()
  {
    return currencyCode;
  }

  public Tender setCurrencyCode(String currencyCode)
  {
    if (currencyCode != null)
    {
      this.currencyCode = currencyCode;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Tender setAttributes(HashMap<String, Object> attributes)
  {
    if (attributes != null)
    {
      this.attributes = attributes;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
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
    Tender tender = (Tender) o;

    return Objects.equals(this.currencyCode, tender.currencyCode) &&
           Objects.equals(this.tenderId, tender.tenderId) &&
           Objects.equals(this.description, tender.description) &&
           Objects.equals(this.attributes, tender.attributes);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(currencyCode, tenderId, description, attributes);
  }

}
