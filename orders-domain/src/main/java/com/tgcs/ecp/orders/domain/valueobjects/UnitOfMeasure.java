package com.tgcs.ecp.orders.domain.valueobjects;

public class UnitOfMeasure
{
  private String uom;
  private NLSText description;

  public UnitOfMeasure()
  {
    uom = "";
    description = new NLSText();
  }


  public String getUom()
  {
    return uom;
  }

  public UnitOfMeasure setUom(String uom)
  {
    this.uom = uom;
    return this;
  }

  public NLSText getDescription()
  {
    return description;
  }

  public UnitOfMeasure setDescription(NLSText description)
  {
    this.description = description;
    return this;
  }
}
