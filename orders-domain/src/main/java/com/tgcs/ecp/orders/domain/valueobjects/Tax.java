package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Tax
{
  private final CurrencyAmount taxAmount;
  private final BigDecimal taxRate;
  private final String rateType;
  private final String taxGroup;
  private final String indicator;
  private final Map<String, Object> attributes;

  private Tax(Builder builder)
  {
    taxAmount = builder.taxAmount;
    taxRate = builder.taxRate;
    rateType = builder.rateType;
    taxGroup = builder.taxGroup;
    indicator = builder.indicator;
    attributes = builder.attributes;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public CurrencyAmount getTaxAmount()
  {
    return taxAmount;
  }

  public BigDecimal getTaxRate()
  {
    return taxRate;
  }

  public String getRateType()
  {
    return rateType;
  }

  public String getTaxGroup()
  {
    return taxGroup;
  }

  public String getIndicator()
  {
    return indicator;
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
    Tax tax = (Tax) o;

    return Objects.equals(this.indicator, tax.indicator) &&
        Objects.equals(this.taxAmount, tax.taxAmount) &&
        Objects.equals(this.taxGroup, tax.taxGroup) &&
        Objects.equals(this.rateType, tax.rateType) &&
        Objects.equals(this.taxRate, tax.taxRate) &&
        Objects.equals(this.attributes, tax.attributes);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(indicator, taxAmount, taxGroup, rateType, taxRate, attributes);
  }

  public static final class Builder
  {
    private CurrencyAmount taxAmount;
    private BigDecimal taxRate;
    private String rateType;
    private String taxGroup;
    private String indicator;
    private Map<String, Object> attributes;

    private Builder()
    {
      this.taxAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
      this.taxRate = BigDecimal.ZERO;
      this.rateType = "";
      this.taxGroup = "";
      this.indicator = "";
      this.attributes = new HashMap<>();
    }

    public Builder taxAmount(CurrencyAmount taxAmount)
    {
      this.taxAmount = Objects.requireNonNull(taxAmount);
      return this;
    }

    public Builder taxRate(BigDecimal taxRate)
    {
      this.taxRate = Objects.requireNonNull(taxRate);
      return this;
    }

    public Builder rateType(String rateType)
    {
      this.rateType = Objects.requireNonNull(rateType);
      return this;
    }

    public Builder taxGroup(String taxGroup)
    {
      this.taxGroup = Objects.requireNonNull(taxGroup);
      return this;
    }

    public Builder indicator(String indicator)
    {
      this.indicator = Objects.requireNonNull(indicator);
      return this;
    }

    public Builder attributes(Map<String, Object> attributes)
    {
      this.attributes = Objects.requireNonNull(attributes);
      return this;
    }

    public Tax build()
    {
      return new Tax(this);
    }
  }
}
