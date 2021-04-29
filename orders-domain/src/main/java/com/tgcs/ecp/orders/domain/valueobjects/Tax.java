package com.tgcs.ecp.orders.domain.valueobjects;

import java.math.BigDecimal;
import java.util.HashMap;

public class Tax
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
    this.taxAmount = taxAmount;
    return this;
  }

  public BigDecimal getTaxRate()
  {
    return taxRate;
  }

  public Tax setTaxRate(BigDecimal taxRate)
  {
    this.taxRate = taxRate;
    return this;
  }

  public String getRateType()
  {
    return rateType;
  }

  public Tax setRateType(String rateType)
  {
    this.rateType = rateType;
    return this;
  }

  public String getTaxGroup()
  {
    return taxGroup;
  }

  public Tax setTaxGroup(String taxGroup)
  {
    this.taxGroup = taxGroup;
    return this;
  }

  public String getIndicator()
  {
    return indicator;
  }

  public Tax setIndicator(String indicator)
  {
    this.indicator = indicator;
    return this;
  }

  public HashMap<String, Object> getAttributes()
  {
    return attributes;
  }

  public Tax setAttributes(HashMap<String, Object> attributes)
  {
    this.attributes = attributes;
    return this;
  }
}
