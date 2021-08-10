package com.tgcs.ecp.orders.domain.valueobjects;

public enum EntryMethod
{
  SCANNED("SCANNED"),

  MANUAL("MANUAL"),

  PRESET("PRESET"),

  AUTOMATIC("AUTOMATIC");

  private String value;

  EntryMethod(String value)
  {
    this.value = value;
  }

  public String getValue()
  {
    return this.value;
  }
}
