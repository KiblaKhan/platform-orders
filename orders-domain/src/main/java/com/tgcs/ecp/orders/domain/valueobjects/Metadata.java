package com.tgcs.ecp.orders.domain.valueobjects;

import java.time.OffsetDateTime;

public class Metadata
{
  private String modelVersion;
  private int entityVersion;
  private OffsetDateTime creationTimeStamp;
  private OffsetDateTime  lastModificationTimeStamp;
  private String lastModificationUser;

  public String getModelVersion()
  {
    return modelVersion;
  }

  public Metadata setModelVersion(String modelVersion)
  {
    this.modelVersion = modelVersion;
    return this;
  }

  public int getEntityVersion()
  {
    return entityVersion;
  }

  public Metadata setEntityVersion(int entityVersion)
  {
    this.entityVersion = entityVersion;
    return this;
  }

  public OffsetDateTime getCreationTimeStamp()
  {
    return creationTimeStamp;
  }

  public Metadata setCreationTimeStamp(OffsetDateTime creationTimeStamp)
  {
    this.creationTimeStamp = creationTimeStamp;
    return this;
  }

  public OffsetDateTime getLastModificationTimeStamp()
  {
    return lastModificationTimeStamp;
  }

  public Metadata setLastModificationTimeStamp(OffsetDateTime lastModificationTimeStamp)
  {
    this.lastModificationTimeStamp = lastModificationTimeStamp;
    return this;
  }

  public String getLastModificationUser()
  {
    return lastModificationUser;
  }

  public Metadata setLastModificationUser(String lastModificationUser)
  {
    this.lastModificationUser = lastModificationUser;
    return this;
  }
}
