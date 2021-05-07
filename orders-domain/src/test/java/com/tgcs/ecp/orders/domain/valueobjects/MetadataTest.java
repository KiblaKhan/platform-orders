package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class MetadataTest
{
  @Test
  public void metadataTest()
  {
    String modelVersion = "Beta_but_really_final_2.0";
    OffsetDateTime dateTime = LocalDateTime.parse("1981-09-19T20:00:00.000", DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();
    String user = "BillGates";

    var metadata = Metadata.newBuilder().build();

    assertNotNull(metadata);
    assertEquals("", metadata.getModelVersion());
    assertEquals(1, metadata.getEntityVersion());
    assertEquals("", metadata.getLastModificationUser());

    metadata = Metadata.newBuilder()
            .modelVersion(modelVersion)
            .creationTimestamp(dateTime)
            .lastModificationTimestamp(dateTime)
            .lastModificationUser(user)
            .build();

    assertNotNull(metadata);
    assertEquals(modelVersion, metadata.getModelVersion());
    assertEquals(dateTime, metadata.getLastModificationTimestamp());
    assertEquals(dateTime, metadata.getCreationTimestamp());
    assertEquals(user, metadata.getLastModificationUser());
  }

  @Test
  public void metadataEqualsTest()
  {
    var metadata1 = Metadata.newBuilder().build();
    var metadata2 = Metadata.newBuilder().build();
    OffsetDateTime now = OffsetDateTime.now();
    OffsetDateTime dateTime = LocalDateTime.parse("1981-09-19T20:00:00.000", DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();

    metadata1 = Metadata.newBuilder()
            .creationTimestamp(now)
            .lastModificationTimestamp(now)
            .modelVersion("test")
            .entityVersion(66)
            .build();

    metadata2 = Metadata.newBuilder()
            .creationTimestamp(now)
            .lastModificationTimestamp(now)
            .modelVersion("test")
            .entityVersion(66)
            .build();

    assertTrue(metadata1.equals(metadata1));
    assertTrue(metadata1.equals(metadata2));
    assertEquals(metadata1.hashCode(), metadata2.hashCode());

    metadata2 = Metadata.newBuilder()
            .creationTimestamp(now)
            .lastModificationTimestamp(dateTime)
            .modelVersion("test")
            .entityVersion(66)
            .build();

    assertFalse(metadata1.equals(metadata2));
    assertFalse(metadata1.equals(null));
    assertNotEquals(metadata1.hashCode(), metadata2.hashCode());
  }

  @Test
  public void metadataExceptionTest()
  {

    assertThrows(IllegalArgumentException.class, () -> Metadata.newBuilder().modelVersion(null).build());
    assertThrows(IllegalArgumentException.class, () -> Metadata.newBuilder().creationTimestamp(null).build());
    assertThrows(IllegalArgumentException.class, () -> Metadata.newBuilder().lastModificationTimestamp(null).build());
    assertThrows(IllegalArgumentException.class, () -> Metadata.newBuilder().lastModificationUser(null).build());
  }
}
