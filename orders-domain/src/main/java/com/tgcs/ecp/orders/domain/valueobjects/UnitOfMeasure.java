package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.List;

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
  private List<NLSText> description;

  UnitOfMeasure()
  {
    uom = "";
    description = List.of(new NLSText());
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

  public List<NLSText> getDescription()
  {
    return description;
  }

  public UnitOfMeasure setDescription(List<NLSText> description)
  {
    this.description = description;
    return this;
  }
}
