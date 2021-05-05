package com.tgcs.ecp.orders.domain.valueobjects;

import java.time.OffsetDateTime;
import java.util.Objects;

public class Metadata
{
  private String modelVersion;
  private int entityVersion;
  private OffsetDateTime creationTimestamp;
  private OffsetDateTime lastModificationTimestamp;
  private String lastModificationUser;

  private static final String runtimeExeption = "Cannot set a field with a null object.";

  public Metadata()
  {
    this.modelVersion = "";
    this.entityVersion = 1;
    this.creationTimestamp = OffsetDateTime.now();
    this.lastModificationTimestamp = OffsetDateTime.now();
    this.lastModificationUser = "";
  }

  public String getModelVersion()
  {
    return modelVersion;
  }

  public Metadata setModelVersion(String modelVersion)
  {
    if (modelVersion != null)
    {
      this.modelVersion = modelVersion;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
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

  public OffsetDateTime getCreationTimestamp()
  {
    return creationTimestamp;
  }

  public Metadata setCreationTimestamp(OffsetDateTime creationTimestamp)
  {
    if (creationTimestamp != null)
    {
      this.creationTimestamp = creationTimestamp;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public OffsetDateTime getLastModificationTimestamp()
  {
    return lastModificationTimestamp;
  }

  public Metadata setLastModificationTimestamp(OffsetDateTime lastModificationTimestamp)
  {
    if (lastModificationTimestamp != null)
    {
      this.lastModificationTimestamp = lastModificationTimestamp;
      return this;
    }
    else
    {
      throw new RuntimeException(runtimeExeption);
    }
  }

  public String getLastModificationUser()
  {
    return lastModificationUser;
  }

  public Metadata setLastModificationUser(String lastModificationUser)
  {
    if (lastModificationUser != null)
    {
      this.lastModificationUser = lastModificationUser;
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
    Metadata metadata = (Metadata) o;

    return Objects.equals(this.entityVersion, metadata.entityVersion) &&
           Objects.equals(this.modelVersion, metadata.modelVersion) &&
           Objects.equals(this.lastModificationUser, metadata.lastModificationUser) &&
           Objects.equals(this.creationTimestamp, metadata.creationTimestamp) &&
           Objects.equals(this.lastModificationTimestamp, metadata.lastModificationTimestamp);
  }

  @Override
  public int hashCode()
  {
    return Objects.hash(creationTimestamp, lastModificationTimestamp, lastModificationUser, entityVersion, modelVersion);
  }

}
