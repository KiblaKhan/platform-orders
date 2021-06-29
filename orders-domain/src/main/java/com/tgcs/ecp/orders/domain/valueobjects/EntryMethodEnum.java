package com.tgcs.ecp.orders.domain.valueobjects;

public enum EntryMethodEnum
{
  SCANNED("SCANNED"),

  MANUAL("MANUAL"),

  PRESET("PRESET"),

  AUTOMATIC("AUTOMATIC");

  private String value;

  EntryMethodEnum(String value)
  {
    this.value = value;
  }

  public String getValue()
  {
    return this.value;
  }
}
