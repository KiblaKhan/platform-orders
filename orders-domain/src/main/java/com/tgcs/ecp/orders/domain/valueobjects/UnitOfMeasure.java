package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;

import java.util.Objects;

public final class UnitOfMeasure
{
  private final String uom;
  private final MultilingualText description;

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

  public MultilingualText getDescription()
  {
    return description;
  }

  public static final class Builder
  {
    private String uom;
    private MultilingualText description;

    private Builder()
    {
      this.uom = "";
      this.description = MultilingualText.newBuilder().build();
    }

    public Builder uom(String uom)
    {
      this.uom = Objects.requireNonNull(uom);
      return this;
    }

    public Builder description(MultilingualText description)
    {
      this.description = Objects.requireNonNull(description);
      return this;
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
