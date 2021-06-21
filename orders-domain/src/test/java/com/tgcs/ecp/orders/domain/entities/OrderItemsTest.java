package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.exception.UnknownOrderItemException;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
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
    var itemId = "123";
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
    var orderItemId1 = "123";
    var orderItemId2 = "456";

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
    var orderItemId1 = "123";
    var orderItemId2 = "456";

    var orderItem1 = OrderItem.newBuilder().orderItemId(orderItemId1).build();
    var orderItem2 = OrderItem.newBuilder().orderItemId(orderItemId2).voided(true).build();

    var items = new OrderItems();

    items.addOrderItem(orderItem1);
    items.addOrderItem(orderItem2);

    assertNotNull(items);
    assertEquals(orderItem1, items.getItemById(new OrderItemId(orderItemId1)));
    assertNotEquals(orderItem2, items.getItemById(new OrderItemId(orderItemId1)));

  }

  @Test
  public void containsOrderItemTest()
  {
    var orderItemId = "123";
    var orderItem = OrderItem.newBuilder().orderItemId(orderItemId).build();
    var items = new OrderItems();
    items.addOrderItem(orderItem);

    assertNotNull(items);
    assertTrue(items.containsOrderItem(new OrderItemId(orderItemId)));

    assertThrows(NullPointerException.class, () -> items.addOrderItem(null));
  }

  @Test
  public void getAmountTest()
  {
    var orderItemId = "123";
    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
            .quantity(BigDecimal.ONE)
            .build();

    var orderItemId2 = "123";
    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(orderItemId2)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(5)))
            .quantity(BigDecimal.ONE)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);
    items.addOrderItem(orderItem2);

    assertNotNull(items);

    assertEquals(BigDecimal.valueOf(15), items.getAmount());
    assertEquals(BigDecimal.valueOf(15), items.getAmountWithoutTax());
  }

  @Test
  public void voidItemNotPresent()
  {
    var orderItemId = "444";

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    assertThrows(UnknownOrderItemException.class, () -> order.voidOrderItem(new OrderItemId(orderItemId)));
  }

  @Test
  public void voidItemTest()
  {
    var orderItemId = "444";
    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
            .quantity(BigDecimal.ONE)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    assertNotNull(items.getItemById(new OrderItemId(orderItemId)));

    items.voidOrderItem(new OrderItemId(orderItemId));

    assertTrue(items.getItemById(new OrderItemId(orderItemId)).isVoided());
  }

}
