package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Tender
{
  private final String tenderId;
  private final NLSText description;
  private final String currencyCode;
  private final Map<String, Object> attributes;

  private Tender(Builder builder)
  {
    tenderId = builder.tenderId;
    description = builder.description;
    currencyCode = builder.currencyCode;
    attributes = builder.attributes;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public String getTenderId()
  {
    return tenderId;
  }

  public NLSText getDescription()
  {
    return description;
  }

  public String getCurrencyCode()
  {
    return currencyCode;
  }

  public Map<String, Object> getAttributes()
  {
    return Collections.unmodifiableMap(attributes);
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

  public static final class Builder
  {
    private String tenderId;
    private NLSText description;
    private String currencyCode;
    private Map<String, Object> attributes;

    private Builder()
    {
      this.tenderId = "";
      this.description = NLSText.newBuilder().build();
      this.currencyCode = "";
      this.attributes = new HashMap<>();
    }

    public Builder tenderId(String tenderId)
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

    public Builder description(NLSText description)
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

    public Builder currencyCode(String currencyCode)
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

    public Builder attributes(Map<String, Object> attributes)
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

    public Tender build()
    {
      return new Tender(this);
    }
  }

}
