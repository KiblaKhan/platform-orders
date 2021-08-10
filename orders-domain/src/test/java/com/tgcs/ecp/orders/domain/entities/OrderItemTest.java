package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.EntryMethod;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Currency;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class OrderItemTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @Test
  public void orderItemTest()
  {
    String itemId = "66";

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem = OrderItem.newBuilder()
        .orderItemId(itemId)
        .catalogItem(catalogItem)
        .currency(currencyEUR)
        .build();

    var quantity = BigDecimal.TEN;
    var unitPrice = new CurrencyAmount(currencyEUR, BigDecimal.ONE);
    var amount = new CurrencyAmount(currencyEUR, BigDecimal.TEN);
    var tax = Tax.newBuilder().build();
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");

    assertNotNull(orderItem);

    orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .quantity(quantity)
            .voided(false)
            .unitPrice(unitPrice)
            .taxes(Arrays.asList(tax))
            .attributes(attributes)
            .entryData(itemId)
            .entryMethod(EntryMethod.MANUAL)
            .currency(currencyEUR)
            .build();

    assertNotNull(orderItem);

    assertEquals(itemId, orderItem.getId().toString());
    assertEquals(quantity, orderItem.getQuantity());
    assertEquals(catalogItem, orderItem.getItem());
    assertEquals(unitPrice, orderItem.getUnitPrice());
    assertEquals(amount, orderItem.getAmountWithoutTax());
    assertEquals(amount, orderItem.getAmount());
    assertFalse(orderItem.isVoided());
    assertNotNull(orderItem.getTaxes().get(0));
    assertEquals(tax, orderItem.getTaxes().get(0));
    assertNotNull(orderItem.getAttributes());
    assertEquals(attributes, orderItem.getAttributes());
    assertEquals(itemId, orderItem.getEntryData());
    assertEquals(EntryMethod.MANUAL, orderItem.getEntryMethod());
    orderItem.voidItem();
    assertTrue(orderItem.isVoided());
    assertNull(orderItem.getParentOrderItemId());
  }

  @Test
  public void orderItemEqualsTest()
  {
    String itemId = "123";
    String itemDiffId = "66";

    var catalogItem = CatalogItem.newBuilder().catalogItemId("123").build();

    var orderItem1 = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .currency(currencyEUR)
            .build();

    var orderItem2 = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .voided(true)
            .currency(currencyEUR)
            .build();

    var orderItem3 = OrderItem.newBuilder()
            .orderItemId(itemDiffId)
            .catalogItem(catalogItem)
            .currency(currencyEUR)
            .build();

    assertEquals(orderItem1, orderItem2);
    assertNotEquals(orderItem3, orderItem2);
  }

  @Test
  public void orderItemExceptionTest()
  {
    String orderItemId = "123";

    assertThrows(NullPointerException.class, () -> OrderItem.newBuilder().orderItemId(orderItemId).catalogItem(null).build());
    assertThrows(NullPointerException.class, () -> OrderItem.newBuilder().orderItemId(orderItemId).unitPrice(null).build());
    assertThrows(NullPointerException.class, () -> OrderItem.newBuilder().orderItemId(orderItemId).quantity(null).build());
    assertThrows(NullPointerException.class, () -> OrderItem.newBuilder().orderItemId(orderItemId).attributes(null).build());
    assertThrows(NullPointerException.class, () -> OrderItem.newBuilder().orderItemId(orderItemId).taxes(null).build());
    assertThrows(NullPointerException.class, () -> OrderItem.newBuilder().orderItemId(orderItemId).entryMethod(null).build());
  }

  @Test
  public void voidItemAlreadyVoidedTest()
  {
    var orderItemId = "444";

    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(catalogItem)
            .voided(true)
            .currency(currencyEUR)
            .build();

    assertThrows(EcpException.class, orderItem::voidItem);
  }

  @Test
  public void voidItemTest()
  {
    var orderItemId = "444";

    var catalogItem = CatalogItem.newBuilder().catalogItemId("123").build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(catalogItem)
            .currency(currencyEUR)
            .build();

    assertFalse(orderItem.isVoided());
    orderItem.voidItem();
    assertTrue(orderItem.isVoided());
  }

  @Test
  public void changeItemQuantityNullTest()
  {
    var catalogItem = CatalogItem.newBuilder().catalogItemId("item").build();

    var item = OrderItem.newBuilder().orderItemId("123").catalogItem(catalogItem).currency(currencyEUR).build();

    assertThrows(NullPointerException.class, () -> item.setQuantity(null));
  }

  @Test
  public void changeItemQuantityNegativeValueTest()
  {
    var orderItemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .voided(false)
            .currency(currencyEUR)
            .build();

    assertThrows(EcpException.class, () -> orderItem.setQuantity(BigDecimal.valueOf(-10)));
  }

  @Test
  public void changeItemQuantityItemAlreadyVoidedTest()
  {
    var orderItemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .voided(true)
            .amountWithoutTax(new CurrencyAmount(currencyEUR, BigDecimal.ONE))
            .amount(new CurrencyAmount(currencyEUR, BigDecimal.ONE))
            .currency(currencyEUR)
            .build();

    assertThrows(EcpException.class, () -> orderItem.setQuantity(BigDecimal.TEN));

  }

  @Test
  public void changeItemQuantityItemChangeQuantityNotAllowedTest()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(false).build())
            .currency(currencyEUR)
            .build();

    assertThrows(EcpException.class, () -> orderItem.setQuantity(BigDecimal.TEN));
  }

  @Test
  public void changeItemQuantityTest()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    assertNotNull(orderItem);

    orderItem.setQuantity(BigDecimal.TEN);
    assertNotNull(orderItem);
    assertEquals(BigDecimal.TEN, orderItem.getQuantity());
  }

  @Test
  public void isChildItemTest()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .parentOrderItemId("123")
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    assertThat(orderItem.isChildItem()).isTrue();
  }

  @Test
  public void setUnitPriceNegativePriceItemTest()
  {
    var item = CatalogItem.newBuilder().catalogItemId("123").negativePrice(true).build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("123")
            .catalogItem(item)
            .quantity(BigDecimal.ONE)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .currency(currencyEUR)
            .build();

    assertThat(orderItem.getUnitPrice().getAmount()).isEqualTo(BigDecimal.TEN.negate());
  }

  @Test
  public void noPriceNegativePriceItemTest()
  {
    var item = CatalogItem.newBuilder().catalogItemId("123").negativePrice(true).build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("123")
            .catalogItem(item)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    assertThat(orderItem.getUnitPrice()).isNull();
  }
}
