package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Objects;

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
    if (uom != null && !uom.isEmpty())
    {
      this.uom = uom;
    }
    return this;
  }

  public NLSText getDescription()
  {
    return description;
  }

  public UnitOfMeasure setDescription(NLSText description)
  {
    if (description != null)
    {
      this.description = description;
    }
    return this;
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
    UnitOfMeasure uom = (UnitOfMeasure) o;

    return Objects.equals(this.uom, uom.uom) &&
           Objects.equals(this.description, uom.description);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(uom, description);
  }

}
