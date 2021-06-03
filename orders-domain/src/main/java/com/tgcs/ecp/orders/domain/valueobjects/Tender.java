package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.orders.domain.ids.TenderId;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Tender
{
  private final TenderId tenderId;
  private final MultilingualText description;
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

  public TenderId getTenderId()
  {
    return tenderId;
  }

  public MultilingualText getDescription()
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
    private TenderId tenderId;
    private MultilingualText description;
    private String currencyCode;
    private Map<String, Object> attributes;

    private Builder()
    {
      this.tenderId = null;
      this.description = MultilingualText.newBuilder().build();
      this.currencyCode = "";
      this.attributes = new HashMap<>();
    }

    public Builder tenderId(String tenderId)
    {
      this.tenderId = new TenderId(Objects.requireNonNull(tenderId));
      return this;
    }

    public Builder description(MultilingualText description)
    {
      this.description = Objects.requireNonNull(description);
      return this;
    }

    public Builder currencyCode(String currencyCode)
    {
      this.currencyCode = Objects.requireNonNull(currencyCode);
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      this.attributes = Objects.requireNonNull(attributes);
      return this;
    }

    public Tender build()
    {
      return new Tender(this);
    }
  }

}
