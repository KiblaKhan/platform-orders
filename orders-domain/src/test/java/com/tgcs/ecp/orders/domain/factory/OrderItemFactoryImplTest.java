package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.ItemId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class OrderItemFactoryImplTest
{
  @MockBean
  private ItemService itemService;

  @MockBean
  private PriceService priceService;

  @MockBean
  private StringIdGenerator stringIdGenerator;

  @MockBean
  private TenderService tenderService;

  @Autowired
  private OrderItemFactoryImpl orderItemFactory;

  @Test
  public void createOrderItemTest()
  {
    OrderItemId orderItemId = new OrderItemId("123");
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem.newBuilder()
            .itemId(new ItemId(itemId))
            .build();

    CurrencyAmount amount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE);

    when(itemService.getItem(anyString())).thenReturn(catalogItem);
    when(priceService.getUnitPrice(anyString())).thenReturn(amount);
    when(stringIdGenerator.generateId()).thenReturn("123");

    OrderItem orderItem = orderItemFactory.create(itemId);
    assertNotNull(orderItem);
    assertEquals(orderItemId, orderItem.getId());
    assertEquals(itemId, orderItem.getItem().getItemId().getValue());
    assertEquals("EUR", orderItem.getUnitPrice().getCurrency().getCurrencyCode());
    assertEquals(new BigDecimal(1), orderItem.getUnitPrice().getAmount());
  }

  @Test
  public void createOrderItemExceptionTest()
  {
    when(itemService.getItem(anyString())).thenThrow(new RuntimeException("Item not found!"));
    when(stringIdGenerator.generateId()).thenReturn("123");

    try
    {
      orderItemFactory.create("999");
      Assertions.fail("Exception was not thrown");
    }
    catch (Exception ex)
    {
      assertEquals("Item not found!", ex.getMessage());
    }
  }
}
