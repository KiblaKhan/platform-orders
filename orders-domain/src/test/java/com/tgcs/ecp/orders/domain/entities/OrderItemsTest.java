package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.exception.UnknownOrderItemException;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderItemsTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @Test
  public void getItemsListTest()
  {
    var itemId = "123";
    var items = new OrderItems(currencyEUR);

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .currency(currencyEUR)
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

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem1 = OrderItem.newBuilder().orderItemId(orderItemId1).catalogItem(catalogItem).quantity(BigDecimal.ONE).currency(currencyEUR).build();
    var orderItem2 = OrderItem.newBuilder().orderItemId(orderItemId2).catalogItem(catalogItem).quantity(BigDecimal.valueOf(2)).voided(true).currency(currencyEUR).build();

    var items = new OrderItems(currencyEUR);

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

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem1 = OrderItem.newBuilder().orderItemId(orderItemId1).catalogItem(catalogItem).currency(currencyEUR).build();
    var orderItem2 = OrderItem.newBuilder().orderItemId(orderItemId2).catalogItem(catalogItem).voided(true).currency(currencyEUR).build();

    var items = new OrderItems(currencyEUR);

    items.addOrderItem(orderItem1);
    items.addOrderItem(orderItem2);

    assertNotNull(items);
    assertEquals(orderItem1, items.getItemById(new OrderItemId(orderItemId1)).get());
    assertNotEquals(orderItem2, items.getItemById(new OrderItemId(orderItemId1)).get());

  }

  @Test
  public void getItemsByParentOrderItemIdTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String catalogId3 = "68";
    String itemId1 = "1";
    String itemId2 = "2";
    String itemId3 = "3";

    var catalogItem1 = CatalogItem.newBuilder().catalogId(catalogId1).catalogItemId(itemId1).build();
    var catalogItem2 = CatalogItem.newBuilder().catalogId(catalogId2).catalogItemId(itemId2).build();
    var catalogItem3 = CatalogItem.newBuilder().catalogId(catalogId3).catalogItemId(itemId3).build();

    var orderItem1 = OrderItem.newBuilder()
            .orderItemId(itemId1)
            .catalogItem(catalogItem1)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();
    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(itemId2)
            .parentOrderItemId(itemId1)
            .catalogItem(catalogItem2)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();
    var orderItem3 = OrderItem.newBuilder()
            .orderItemId(itemId3)
            .parentOrderItemId(itemId2)
            .catalogItem(catalogItem3)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItems orderItemList = new OrderItems(currencyEUR);
    orderItemList.addOrderItem(orderItem1);
    orderItemList.addOrderItem(orderItem2);
    orderItemList.addOrderItem(orderItem3);

    assertThat(orderItemList.getChildItems(orderItem1.getId())).hasSize(2);
    assertThat(orderItemList.getChildItems(orderItem1.getId()).get(0)).isEqualTo(orderItem2);
    assertThat(orderItemList.getChildItems(orderItem1.getId()).get(1)).isEqualTo(orderItem3);
  }

  @Test
  public void containsOrderItemTest()
  {
    var orderItemId = "123";
    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem = OrderItem.newBuilder().orderItemId(orderItemId).catalogItem(catalogItem).currency(currencyEUR).build();
    var items = new OrderItems(currencyEUR);
    items.addOrderItem(orderItem);

    assertNotNull(items);
    assertTrue(items.containsOrderItem(new OrderItemId(orderItemId)));

    assertThrows(NullPointerException.class, () -> items.addOrderItem(null));
  }

  @Test
  public void getAmountTest()
  {
    var orderItemId = "123";

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(catalogItem)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    var orderItemId2 = "123";
    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(orderItemId2)
            .catalogItem(catalogItem)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.valueOf(5)))
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    var items = new OrderItems(currencyEUR);
    items.addOrderItem(orderItem);
    items.addOrderItem(orderItem2);

    assertNotNull(items);

    assertEquals(BigDecimal.valueOf(15), items.getAmount().getAmount());
    assertEquals(BigDecimal.valueOf(15), items.getAmountWithoutTax().getAmount());
  }

  @Test
  public void voidItemNullTest()
  {
    var items = new OrderItems(currencyEUR);

    assertThrows(NullPointerException.class, () -> items.voidOrderItem(null));
  }

  @Test
  public void voidItemNotPresentTest()
  {
    var orderItemId = "444";

    var items = new OrderItems(currencyEUR);

    assertThrows(UnknownOrderItemException.class, () -> items.voidOrderItem(new OrderItemId(orderItemId)));
  }

  @Test
  public void voidItemTest()
  {
    var orderItemId = "444";

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .catalogItem(catalogItem)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    var items = new OrderItems(currencyEUR);
    items.addOrderItem(orderItem);

    assertNotNull(items.getItemById(new OrderItemId(orderItemId)).get());

    items.voidOrderItem(new OrderItemId(orderItemId));

    assertTrue(items.getItemById(new OrderItemId(orderItemId)).get().isVoided());
  }

  @Test
  public void voidItemWithLinkedItemTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String catalogId3 = "68";
    String itemId1 = "1";
    String itemId2 = "2";
    String itemId3 = "3";

    var catalogItem1 = CatalogItem.newBuilder().catalogId(catalogId1).catalogItemId(itemId1).build();
    var catalogItem2 = CatalogItem.newBuilder().catalogId(catalogId2).catalogItemId(itemId2).build();
    var catalogItem3 = CatalogItem.newBuilder().catalogId(catalogId3).catalogItemId(itemId3).build();

    var orderItem1 = OrderItem.newBuilder()
            .orderItemId(itemId1)
            .catalogItem(catalogItem1)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();
    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(itemId2)
            .parentOrderItemId(itemId1)
            .catalogItem(catalogItem2)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();
    var orderItem3 = OrderItem.newBuilder()
            .orderItemId(itemId3)
            .parentOrderItemId(itemId2)
            .catalogItem(catalogItem3)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItems orderItemList = new OrderItems(currencyEUR);
    orderItemList.addOrderItem(orderItem1);
    orderItemList.addOrderItem(orderItem2);
    orderItemList.addOrderItem(orderItem3);

    orderItemList.voidOrderItem(new OrderItemId(itemId1));
    assertThat(orderItemList.getItems().get(0).isVoided()).isTrue();
    assertThat(orderItemList.getItems().get(1).isVoided()).isTrue();
    assertThat(orderItemList.getItems().get(2).isVoided()).isTrue();
  }

  @Test
  public void changeItemQuantityNullParametersTest()
  {
    var items = new OrderItems(currencyEUR);

    var orderItemId = new OrderItemId("123");

    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(null, BigDecimal.TEN));
    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(orderItemId, null));
    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(null, null));
  }

  @Test
  public void changeItemQuantityItemNotPresentTest()
  {
    var orderItemId = new OrderItemId("444");

    var items = new OrderItems(currencyEUR);

    assertThrows(UnknownOrderItemException.class, () -> items.changeItemQuantity(orderItemId, BigDecimal.TEN));
  }

  @Test
  public void changeItemQuantityTest()
  {
    var orderItemId = "123";

    var orderItem = OrderItem.newBuilder()
            .catalogItem(CatalogItem.newBuilder().catalogItemId("456").quantityChangeAllowed(true).build())
            .orderItemId(orderItemId)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    var items = new OrderItems(currencyEUR);
    items.addOrderItem(orderItem);
    assertEquals(BigDecimal.ONE, items.getItems().get(0).getQuantity());

    items.changeItemQuantity(new OrderItemId(orderItemId), BigDecimal.TEN);
    assertEquals(BigDecimal.TEN, items.getItems().get(0).getQuantity());
  }

  @Test
  public void changeItemQuantityWithLinkedItemTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String catalogId3 = "68";
    String itemId1 = "1";
    String itemId2 = "2";
    String itemId3 = "3";

    var catalogItem1 = CatalogItem.newBuilder().catalogId(catalogId1).catalogItemId(itemId1).quantityChangeAllowed(true).build();
    var catalogItem2 = CatalogItem.newBuilder().catalogId(catalogId2).catalogItemId(itemId2).quantityChangeAllowed(true).build();
    var catalogItem3 = CatalogItem.newBuilder().catalogId(catalogId3).catalogItemId(itemId3).quantityChangeAllowed(true).build();

    var orderItem1 = OrderItem.newBuilder()
            .orderItemId(itemId1)
            .catalogItem(catalogItem1)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();
    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(itemId2)
            .parentOrderItemId(itemId1)
            .catalogItem(catalogItem2)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();
    var orderItem3 = OrderItem.newBuilder()
            .orderItemId(itemId3)
            .parentOrderItemId(itemId2)
            .catalogItem(catalogItem3)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItems orderItemList = new OrderItems(currencyEUR);
    orderItemList.addOrderItem(orderItem1);
    orderItemList.addOrderItem(orderItem2);
    orderItemList.addOrderItem(orderItem3);

    assertThat(orderItemList.getChildItems(orderItem1.getId())).hasSize(2);
    assertThat(orderItemList.getChildItems(orderItem1.getId()).get(0)).isEqualTo(orderItem2);
    assertThat(orderItemList.getChildItems(orderItem1.getId()).get(1)).isEqualTo(orderItem3);

    orderItemList.changeItemQuantity(new OrderItemId(itemId1), BigDecimal.TEN);
    assertThat(orderItemList.getItems().get(0).getQuantity()).isEqualTo(BigDecimal.TEN);
    assertThat(orderItemList.getItems().get(1).getQuantity()).isEqualTo(BigDecimal.TEN);
    assertThat(orderItemList.getItems().get(2).getQuantity()).isEqualTo(BigDecimal.TEN);
  }

  @Test
  public void getCountsWhenDepositTest()
  {
    var orderItemId1 = "123";
    var orderItemId2 = "456";
    var catalogItemId1 = "1234";
    var catalogItemId2 = "1235";

    CatalogItem catalogItem1 = CatalogItem
            .newBuilder()
            .catalogId("CATALOG_1")
            .catalogItemId(catalogItemId1)
            .depositItem(true)
            .build();

    CatalogItem catalogItem2 = CatalogItem
            .newBuilder()
            .catalogId("CATALOG_2")
            .catalogItemId(catalogItemId2)
            .build();

    var orderItem1 = OrderItem.newBuilder().orderItemId(orderItemId1).quantity(BigDecimal.ONE).catalogItem(catalogItem2).currency(currencyEUR).build();
    var orderItem2 = OrderItem.newBuilder().orderItemId(orderItemId2).quantity(BigDecimal.valueOf(2)).catalogItem(catalogItem1).currency(currencyEUR).build();

    var items = new OrderItems(currencyEUR);

    items.addOrderItem(orderItem1);
    items.addOrderItem(orderItem2);

    assertNotNull(items);
    assertEquals(1, items.getActiveItemsCount());
    assertEquals(3, items.getItemsCount());
  }
}
