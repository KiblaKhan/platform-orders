package com.tgcs.ecp.orders.domain.valueobjects;

public class UnitOfMeasure
{
  public String getUom()
  {
    return uom;
  }

  public UnitOfMeasure setUom(String uom)
  {
    this.uom = uom;
    return this;
  }

  private String uom;
}
