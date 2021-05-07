package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Objects;

public final class Tax
{
  private CurrencyAmount taxAmount;
  private BigDecimal taxRate;
  private String rateType;
  private String taxGroup;
  private String indicator;
  private HashMap<String, Object> attributes;

  public Tax()
  {
    this.taxAmount = new CurrencyAmount();
    this.taxRate = BigDecimal.ZERO;
    this.rateType = "";
    this.taxGroup = "";
    this.indicator = "";
    this.attributes = new HashMap<>();
  }

  public CurrencyAmount getTaxAmount()
  {
    return taxAmount;
  }

  public Tax setTaxAmount(CurrencyAmount taxAmount)
  {
    if (Objects.isNull(taxAmount))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.taxAmount = taxAmount;
      return this;
    }
  }

  public BigDecimal getTaxRate()
  {
    return taxRate;
  }

  public Tax setTaxRate(BigDecimal taxRate)
  {
    if (Objects.isNull(taxRate))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.taxRate = taxRate;
      return this;
    }
  }

  public String getRateType()
  {
    return rateType;
  }

  public Tax setRateType(String rateType)
  {
    if (Objects.isNull(rateType))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.rateType = rateType;
      return this;
    }
  }

  public String getTaxGroup()
  {
    return taxGroup;
  }

  public Tax setTaxGroup(String taxGroup)
  {
    if (Objects.isNull(taxGroup))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.taxGroup = taxGroup;
      return this;
    }
  }

  public String getIndicator()
  {
    return indicator;
  }

  public Tax setIndicator(String indicator)
  {
    if (Objects.isNull(indicator))
    {
      throw new IllegalArgumentException();
    }
    else
    {
      this.indicator = indicator;
      return this;
    }
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Tax setAttributes(HashMap<String, Object> attributes)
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

}
