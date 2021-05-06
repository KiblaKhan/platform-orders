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

    var metadata = new Metadata();

    assertNotNull(metadata);
    assertEquals("", metadata.getModelVersion());
    assertEquals(1, metadata.getEntityVersion());
    assertEquals("", metadata.getLastModificationUser());

    metadata.setModelVersion(modelVersion)
            .setLastModificationTimestamp(dateTime)
            .setCreationTimestamp(dateTime)
            .setLastModificationUser(user);

    assertNotNull(metadata);
    assertEquals(modelVersion, metadata.getModelVersion());
    assertEquals(dateTime, metadata.getLastModificationTimestamp());
    assertEquals(dateTime, metadata.getCreationTimestamp());
    assertEquals(user, metadata.getLastModificationUser());
  }

  @Test
  public void metadataEqualsTest()
  {
    var metadata1 = new Metadata();
    var metadata2 = new Metadata();
    OffsetDateTime now = OffsetDateTime.now();
    OffsetDateTime dateTime = LocalDateTime.parse("1981-09-19T20:00:00.000", DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();

    metadata1.setCreationTimestamp(now);
    metadata1.setLastModificationTimestamp(now);
    metadata1.setModelVersion("test");
    metadata1.setEntityVersion(66);

    metadata2.setCreationTimestamp(now);
    metadata2.setLastModificationTimestamp(now);
    metadata2.setModelVersion("test");
    metadata2.setEntityVersion(66);

    assertTrue(metadata1.equals(metadata1));
    assertTrue(metadata1.equals(metadata2));
    assertEquals(metadata1.hashCode(), metadata2.hashCode());

    metadata2.setLastModificationTimestamp(dateTime);

    assertFalse(metadata1.equals(metadata2));
    assertFalse(metadata1.equals(null));
    assertNotEquals(metadata1.hashCode(), metadata2.hashCode());
  }

  @Test
  public void metadataExceptionTest()
  {
    var metadata = new Metadata();

    assertThrows(IllegalArgumentException.class, () -> metadata.setModelVersion(null));
    assertThrows(IllegalArgumentException.class, () -> metadata.setCreationTimestamp(null));
    assertThrows(IllegalArgumentException.class, () -> metadata.setLastModificationTimestamp(null));
    assertThrows(IllegalArgumentException.class, () -> metadata.setLastModificationUser(null));
  }
}
