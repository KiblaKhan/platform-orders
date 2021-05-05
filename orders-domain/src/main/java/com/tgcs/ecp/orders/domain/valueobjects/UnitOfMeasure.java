package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Objects;

public class UnitOfMeasure
{
  private String uom;
  private NLSText description;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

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
    if (uom != null)
    {
      this.uom = uom;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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
