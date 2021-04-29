package com.tgcs.ecp.orders.domain.valueobjects;

public class UnitOfMeasure
{
  private String uom = "";

  public String getUom()
  {
    return uom;
  }

  public UnitOfMeasure setUom(String uom)
  {
    this.uom = uom;
    return this;
  }
}
