package com.tgcs.ecp.orders.domain;

import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class OrderItemFactoryTest
{
  @Autowired
  OrderItemFactory orderItemFactory;

  @Test
  public void itemTest()
  {
    OrderItem orderItem = orderItemFactory.createOrderItem("1", "1");
    assertNotNull(orderItem);
    assertEquals("1", orderItem.getItem().getCatalogId());
    assertEquals("1", orderItem.getItem().getItemId());
    assertNotEquals("", orderItem.getItem().getDescription().get(0).getText());
    assertEquals("EUR", orderItem.getUnitPrice().getCurrency().getCurrencyCode());
    assertEquals(new BigDecimal(1), orderItem.getUnitPrice().getAmount());
  }

  @Test
  public void itemNotFoundTest()
  {
    try
    {
      OrderItem orderItem = orderItemFactory.createOrderItem("1", "999");
    }
    catch (Exception ex)
    {
      assertEquals("Item not found!", ex.getMessage());
    }
  }
}
