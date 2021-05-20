package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderItemsTest
{

  @Test
  public void getItemsListTest()
  {
    var itemId = new OrderItemId("123");
    var items = new OrderItems();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .build();

    items.addOrderItem(orderItem);

    var itemsList = items.getItems();

    assertTrue(itemsList.getClass().getSimpleName().equals("UnmodifiableRandomAccessList"));

  }

  @Test
  public void getCountsTest()
  {
    var orderItemId1 = new OrderItemId("123");
    var orderItemId2 = new OrderItemId("456");

    var orderItem1 = OrderItem.newBuilder().orderItemId(orderItemId1).quantity(BigDecimal.ONE).build();
    var orderItem2 = OrderItem.newBuilder().orderItemId(orderItemId2).quantity(BigDecimal.valueOf(2)).voided(true).build();

    var items = new OrderItems();

    items.addOrderItem(orderItem1);
    items.addOrderItem(orderItem2);

    assertNotNull(items);
    assertEquals(1, items.getActiveItemsCount());
    assertEquals(3, items.getItemsCount());
  }

  @Test
  public void getItemByIdTest()
  {
    var orderItemId1 = new OrderItemId("123");
    var orderItemId2 = new OrderItemId("456");

    var orderItem1 = OrderItem.newBuilder().orderItemId(orderItemId1).build();
    var orderItem2 = OrderItem.newBuilder().orderItemId(orderItemId2).voided(true).build();

    var items = new OrderItems();

    items.addOrderItem(orderItem1);
    items.addOrderItem(orderItem2);

    assertNotNull(items);
    assertEquals(orderItem1, items.getItemById(orderItemId1));
    assertNotEquals(orderItem2, items.getItemById(orderItemId1));

  }

  @Test
  public void containsOrderItemTest()
  {
    var orderItemId = new OrderItemId("123");
    var orderItem = OrderItem.newBuilder().orderItemId(orderItemId).build();
    var items = new OrderItems();
    items.addOrderItem(orderItem);

    assertNotNull(items);
    assertTrue(items.containsOrderItem(orderItemId));

    assertThrows(NullPointerException.class, () -> items.addOrderItem(null));
  }

  @Test
  public void getNetAmountTest()
  {
    var orderItemId = new OrderItemId("123");
    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
            .quantity(BigDecimal.ONE)
            .build();

    var orderItemId2 = new OrderItemId("123");
    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(orderItemId2)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(5)))
            .quantity(BigDecimal.ONE)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);
    items.addOrderItem(orderItem2);

    assertNotNull(items);

    assertEquals(BigDecimal.valueOf(15), items.getNetAmount());
    assertEquals(BigDecimal.valueOf(15), items.getGrossAmount());
  }

}
