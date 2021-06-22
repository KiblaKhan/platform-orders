package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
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
  public void voidItemNullTest()
  {
    var items = new OrderItems();

    assertThrows(NullPointerException.class, () -> items.voidOrderItem(null));
  }

  @Test
  public void voidItemNotPresentTest()
  {
    var orderItemId = "444";

    var items = new OrderItems();

    assertThrows(UnknownOrderItemException.class, () -> items.voidOrderItem(new OrderItemId(orderItemId)));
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

  @Test
  public void changeItemQuantityNullParametersTest()
  {
    var items = new OrderItems();

    var orderItemId = new OrderItemId("123");

    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(null, BigDecimal.TEN));
    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(orderItemId, null));
    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(null, null));
  }

  @Test
  public void changeItemQuantityItemNotPresentTest()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantityItemChangeQuantityNotAllowed()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(false).build())
            .build();

    var items = new OrderItems();

    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
            .orderId("111")
            .orderState(OrderStateEnum.BASKET)
            .items(items)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItem.getId(), BigDecimal.TEN));
  }

  @Test
  public void changeItemQuantityTest()
  {
    var orderItemId = "123";

    var orderItem = OrderItem.newBuilder()
            .catalogItem(CatalogItem.newBuilder().catalogItemId("456").quantityChangeAllowed(true).build())
            .orderItemId(orderItemId)
            .quantity(BigDecimal.ONE)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    assertNotNull(items);
    assertEquals(BigDecimal.ONE, items.getItems().get(0).getQuantity());

    items.changeItemQuantity(new OrderItemId(orderItemId), BigDecimal.TEN);
    assertEquals(BigDecimal.TEN, items.getItems().get(0).getQuantity());
  }

}
