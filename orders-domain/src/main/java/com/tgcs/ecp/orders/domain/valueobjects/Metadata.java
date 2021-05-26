package com.tgcs.ecp.orders.domain.valueobjects;

import java.time.OffsetDateTime;
import java.util.Objects;

public final class Metadata
{
  private final String modelVersion;
  private final int entityVersion;
  private final OffsetDateTime creationTimestamp;
  private final OffsetDateTime lastModificationTimestamp;
  private final String lastModificationUser;

  private Metadata(Builder builder)
  {
    modelVersion = builder.modelVersion;
    entityVersion = builder.entityVersion;
    creationTimestamp = builder.creationTimestamp;
    lastModificationTimestamp = builder.lastModificationTimestamp;
    lastModificationUser = builder.lastModificationUser;
  }

  public static Builder newBuilder()
  {
    return new Builder();
  }

  public String getModelVersion()
  {
    return modelVersion;
  }

  public int getEntityVersion()
  {
    return entityVersion;
  }

  public OffsetDateTime getCreationTimestamp()
  {
    return creationTimestamp;
  }

  public OffsetDateTime getLastModificationTimestamp()
  {
    return lastModificationTimestamp;
  }

  public String getLastModificationUser()
  {
    return lastModificationUser;
  }

  public Metadata incrementVersion()
  {
    return Metadata.newBuilder()
            .modelVersion(this.modelVersion)
            .creationTimestamp(this.creationTimestamp)
            .lastModificationTimestamp(OffsetDateTime.now())
            .entityVersion(this.getEntityVersion() + 1)
            .lastModificationUser(this.lastModificationUser)
            .build();
  }

  public static final class Builder
  {
    private String modelVersion;
    private int entityVersion;
    private OffsetDateTime creationTimestamp;
    private OffsetDateTime lastModificationTimestamp;
    private String lastModificationUser;

    private Builder()
    {
      this.modelVersion = "";
      this.entityVersion = 1;
      this.creationTimestamp = OffsetDateTime.now();
      this.lastModificationTimestamp = OffsetDateTime.now();
      this.lastModificationUser = "";
    }

    public Builder modelVersion(String modelVersion)
    {
      this.modelVersion = Objects.requireNonNull(modelVersion);
      return this;
    }

    public Builder entityVersion(int entityVersion)
    {
      this.entityVersion = entityVersion;
      return this;
    }

    public Builder creationTimestamp(OffsetDateTime creationTimestamp)
    {
      this.creationTimestamp = Objects.requireNonNull(creationTimestamp);
      return this;
    }

    public Builder lastModificationTimestamp(OffsetDateTime lastModificationTimestamp)
    {
      this.lastModificationTimestamp = Objects.requireNonNull(lastModificationTimestamp);
      return this;
    }

    public Builder lastModificationUser(String lastModificationUser)
    {
      this.lastModificationUser = Objects.requireNonNull(lastModificationUser);
      return this;
    }

    public Metadata build()
    {
      return new Metadata(this);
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
