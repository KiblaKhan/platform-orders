package com.tgcs.ecp.orders.gateways;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.repository.TenderRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
@MockBean(StringIdGenerator.class)
public class DummyItemServiceTest
{
  @Autowired
  private ItemService itemService;

  @MockBean
  private TenderRepository tenderRepository;

  @Test
  public void itemTest()
  {
    CatalogItem item = itemService.getItem("1");
    assertNotNull(item);
    assertEquals("1", item.getItemId().getValue());
    assertNotEquals("", item.getDescription().getText("en"));
  }

  @Test
  public void itemNotFoundExceptionTest()
  {
    try
    {
      CatalogItem item = itemService.getItem("999");
      Assertions.fail("Exception was not thrown");
    } catch (Exception ex)
    {
      assertEquals("Item not found!", ex.getMessage());
    }
  }
}
