package com.tgcs.ecp.orders.gateways;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.api.handler.GetCatalogItemQueryHandler;
import com.tgcs.ecp.items.api.query.GetCatalogItemQueryResponse;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.items.model.CatalogItemDto;
import com.tgcs.ecp.model.common.MetadataDto;
import com.tgcs.ecp.model.common.MultilingualTextDto;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
@MockBean(StringIdGenerator.class)
@MockBean(OrderValidationService.class)
public class ItemServiceImplTest
{
  @MockBean
  private GetCatalogItemQueryHandler catalogItemQueryHandler;

  @Autowired
  private ItemService itemService;

  @Test
  public void itemTest()
  {
    var itemDto = CatalogItemDto.builder()
        .catalogItemId("1")
        .catalogId("CATALOG_1")
        .minimumQuantity(new BigDecimal("1"))
        .maximumQuantity(new BigDecimal("10000"))
        .salesUnitOfMeasure("EACH")
        .metadata(MetadataDto.builder()
            .creationTimestamp(OffsetDateTime.now())
            .modelVersion("0.0.1")
            .lastModificationUser("TOTO")
            .lastModificationTimestamp(OffsetDateTime.now())
            .build())
        .description(Map.of("default", MultilingualTextDto.builder().text("Item 123").languageCode("default").build()))
        .build();

    when(catalogItemQueryHandler.execute(any())).thenReturn(GetCatalogItemQueryResponse.builder().catalogItemDto(itemDto).build());

    CatalogItem item = itemService.getItem("1");
    assertNotNull(item);
    assertEquals("1", item.getId().getValue());
  }

  @Test
  public void itemByAliasTest()
  {
    var itemDto = CatalogItemDto.builder()
        .catalogItemId("1")
        .aliases(Arrays.asList("testAlias"))
        .minimumQuantity(new BigDecimal("1"))
        .maximumQuantity(new BigDecimal("10000"))
        .salesUnitOfMeasure("EACH")
        .metadata(MetadataDto.builder()
            .creationTimestamp(OffsetDateTime.now())
            .modelVersion("0.0.1")
            .lastModificationUser("TOTO")
            .lastModificationTimestamp(OffsetDateTime.now())
            .build())
        .description(Map.of("default", MultilingualTextDto.builder().text("Item 123").languageCode("default").build()))
        .catalogId("CATALOG_1")
        .build();

    when(catalogItemQueryHandler.execute(any())).thenReturn(GetCatalogItemQueryResponse.builder().catalogItemDto(itemDto).build());

    CatalogItem item = itemService.getItem("testAlias");
    assertNotNull(item);
    assertEquals("1", item.getId().getValue());
  }

  @Test
  public void itemNotFoundExceptionTest()
  {
    when(catalogItemQueryHandler.execute(any())).thenReturn(GetCatalogItemQueryResponse.builder().build());
    try
    {
      itemService.getItem("999");
      Assertions.fail("Exception was not thrown");
    } catch (EcpException ex)
    {
      assertEquals(OrdersText.itemNotFound("999").toString(), ex.getMessage());
    }
  }

  @Test
  public void OtherExceptionTest()
  {
    when(catalogItemQueryHandler.execute(any())).thenThrow(NullPointerException.class);
    try
    {
      itemService.getItem("999");
      Assertions.fail("Exception was not thrown");
    }
    catch (Exception ex)
    {
      assertNull(ex.getMessage());
    }
  }

}
