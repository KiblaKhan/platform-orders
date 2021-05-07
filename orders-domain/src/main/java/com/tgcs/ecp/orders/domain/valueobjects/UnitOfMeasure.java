package com.tgcs.ecp.orders.domain.valueobjects;

import java.util.Objects;

public final class UnitOfMeasure
{
  private final String uom;
  private final NLSText description;

  private UnitOfMeasure(Builder builder)
  {
    uom = builder.uom;
    description = builder.description;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public String getUom()
  {
    return uom;
  }

  public NLSText getDescription()
  {
    return description;
  }

  public static final class Builder
  {
    private String uom;
    private NLSText description;

    private Builder()
    {
      this.uom = "";
      this.description = NLSText.newBuilder().build();
    }

    public Builder uom(String uom)
    {
      if (Objects.isNull(uom))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.uom = uom;
        return this;
      }
    }

    public Builder description(NLSText description)
    {
      if (Objects.isNull(description))
      {
        throw new IllegalArgumentException();
      }
      else
      {
        this.description = description;
        return this;
      }
    }

    public UnitOfMeasure build()
    {
      return new UnitOfMeasure(this);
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
