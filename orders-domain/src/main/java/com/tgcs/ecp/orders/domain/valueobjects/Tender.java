package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.HashMap;
import java.util.Objects;

public final class Tender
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
    if (Objects.isNull(tenderId))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.tenderId = tenderId;
      return this;
    }
  }

  public NLSText getDescription()
  {
    return description;
  }

  public Tender setDescription(NLSText description)
  {
    if (Objects.isNull(description))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.description = description;
      return this;
    }
  }

  public String getCurrencyCode()
  {
    return currencyCode;
  }

  public Tender setCurrencyCode(String currencyCode)
  {
    if (Objects.isNull(currencyCode))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.currencyCode = currencyCode;
      return this;
    }
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Tender setAttributes(HashMap<String, Object> attributes)
  {
    if (Objects.isNull(attributes))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.attributes = attributes;
      return this;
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
