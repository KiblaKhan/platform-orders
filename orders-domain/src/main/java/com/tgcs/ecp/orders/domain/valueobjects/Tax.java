package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Objects;

public class Tax
{
  private CurrencyAmount taxAmount;
  private BigDecimal taxRate;
  private String rateType;
  private String taxGroup;
  private String indicator;
  private HashMap<String, Object> attributes;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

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
    if (taxAmount != null)
    {
      this.taxAmount = taxAmount;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public BigDecimal getTaxRate()
  {
    return taxRate;
  }

  public Tax setTaxRate(BigDecimal taxRate)
  {
    if (taxRate != null)
    {
      this.taxRate = taxRate;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public String getRateType()
  {
    return rateType;
  }

  public Tax setRateType(String rateType)
  {
    if (rateType != null)
    {
      this.rateType = rateType;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public String getTaxGroup()
  {
    return taxGroup;
  }

  public Tax setTaxGroup(String taxGroup)
  {
    if (taxGroup != null)
    {
      this.taxGroup = taxGroup;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public String getIndicator()
  {
    return indicator;
  }

  public Tax setIndicator(String indicator)
  {
    if (indicator != null)
    {
      this.indicator = indicator;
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

  public Tax setAttributes(HashMap<String, Object> attributes)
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
