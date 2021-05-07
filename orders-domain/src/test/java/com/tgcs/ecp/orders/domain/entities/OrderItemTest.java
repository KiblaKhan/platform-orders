package com.tgcs.ecp.orders.domain.entities;


import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class OrderItemTest
{
  @Test
  public void orderItemTest()
  {
    String itemId = "66";
    var orderItem = new OrderItem(new OrderItemId(itemId));

    var catalogItem = CatalogItem.newBuilder().build();
    var quantity = BigDecimal.TEN;
    // var currency = new CurrencyAmount().setAmount(BigDecimal.ONE);
    var currency = CurrencyAmount.newBuilder().amount(BigDecimal.ONE).build();
    var tax = Tax.newBuilder().build();
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    assertNotNull(orderItem);

    orderItem.setItem(catalogItem)
            .setQuantity(quantity)
            .setVoided(true)
            .setUnitPrice(currency)
            .setGrossAmount(currency)
            .setNetAmount(currency)
            .setTaxes(Arrays.asList(tax))
            .setAttributes(attributes);

    assertNotNull(orderItem);

    assertEquals(itemId, orderItem.getId().toString());
    assertEquals(quantity, orderItem.getQuantity());
    assertEquals(catalogItem, orderItem.getItem());
    assertEquals(currency, orderItem.getUnitPrice());
    assertEquals(currency, orderItem.getGrossAmount());
    assertEquals(currency, orderItem.getNetAmount());
    assertTrue(orderItem.isVoided());
    assertNotNull(orderItem.getTaxes().get(0));
    assertEquals(tax, orderItem.getTaxes().get(0));
    assertNotNull(orderItem.getAttributes());
    assertEquals(attributes, orderItem.getAttributes());
  }

  @Test
  public void orderItemEqualsTest()
  {
    String itemId = "123";
    String itemDiffId = "66";
    var orderItem1 = new OrderItem(new OrderItemId(itemId));
    var orderItem2 = new OrderItem(new OrderItemId(itemId));
    var orderItem3 = new OrderItem(new OrderItemId(itemDiffId));

    orderItem2.setVoided(true);

    assertTrue(orderItem1.equals(orderItem2));
    assertFalse(orderItem3.equals(orderItem2));
  }

  @Test
  public void orderItemExceptionTest()
  {
    String itemId = "123";
    var orderItem = new OrderItem(new OrderItemId(itemId));

    assertThrows(IllegalArgumentException.class, () -> orderItem.setItem(null));
    assertThrows(IllegalArgumentException.class, () -> orderItem.setUnitPrice(null));
    assertThrows(IllegalArgumentException.class, () -> orderItem.setQuantity(null));
    assertThrows(IllegalArgumentException.class, () -> orderItem.setGrossAmount(null));
    assertThrows(IllegalArgumentException.class, () -> orderItem.setNetAmount(null));
    assertThrows(IllegalArgumentException.class, () -> orderItem.setAttributes(null));
    assertThrows(IllegalArgumentException.class, () -> orderItem.setTaxes(null));
  }
}
