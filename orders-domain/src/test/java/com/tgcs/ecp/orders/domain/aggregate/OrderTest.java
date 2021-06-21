package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderTest
{
  @Test
  public void orderConstructorTest()
  {
    var order = Order.newBuilder().orderId("123").build();
    assertEquals("123", order.getId().toString());
    assertNotNull(order.getItems());
    assertNotNull(order.getPayments());
    assertNotNull(order.getMetadata());
    assertNotNull(order.getTotals());
    assertNotNull(order.getAttributes());
    assertEquals(OrderStateEnum.BASKET, order.getOrderState());
    assertEquals(OrderStateEnum.BASKET.toString(), order.getOrderState().getValue());
    assertEquals(1, order.getMetadata().getEntityVersion());
  }

  @Test
  public void addNullOrderItemThrows()
  {
    var order = Order.newBuilder().orderId("123").build();
    assertThrows(NullPointerException.class, () -> order.addOrderItem(null));
  }

  @Test
  public void addOrderItemToFinalizedOrder()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .build();

    var od = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    assertThrows(EcpException.class, () -> order.addOrderItem(od));
  }

  @Test
  public void addSingleOrderItemOkay()
  {
    var order = Order.newBuilder().orderId("123").build();
    var od = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(od);

    assertEquals(1, order.getItems().getItemsCount());
    assertEquals(1, order.getMetadata().getEntityVersion());

    var totals = order.getTotals();

    assertEquals(BigDecimal.ONE, totals.getAmount().getAmount());
    assertEquals(BigDecimal.ONE, totals.getAmountWithoutTax().getAmount());
    assertEquals(1, totals.getItemCount());
  }

  @Test
  public void addMultipleOrderItemsOkay()
  {
    var order = Order.newBuilder().orderId("123").build();
    var od1 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);
    var od2 = createDummyOrderItem("n2", BigDecimal.valueOf(0.5), BigDecimal.valueOf(5));

    order.addOrderItem(od1);
    order.addOrderItem(od2);

    assertEquals(6, order.getItems().getActiveItemsCount());
    assertEquals(6, order.getItems().getItemsCount());
    assertEquals(1, order.getMetadata().getEntityVersion());

    var totals = order.getTotals();

    assertEquals(BigDecimal.valueOf(3.5), totals.getAmount().getAmount());
    assertEquals(BigDecimal.valueOf(3.5), totals.getAmountWithoutTax().getAmount());
    assertEquals(6, totals.getItemCount());
  }

  @Test
  public void addSameOrderItemTwiceFails()
  {
    var order = Order.newBuilder().orderId("123").build();
    var od1 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);
    var od2 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(od1);
    assertThrows(EcpException.class, () -> order.addOrderItem(od2));
  }

  @Test
  public void addNullOrderPaymentThrows()
  {
    var order = Order.newBuilder().orderId("123").build();
    assertThrows(NullPointerException.class, () -> order.addOrderPayment(null));
  }

  @Test
  public void addOrderPaymentToFinalizedOrder()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .build();

    var od = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");

    assertThrows(EcpException.class, () -> order.addOrderPayment(od));
  }

  @Test
  public void addSingleOrderPaymentOkay()
  {
    var order = Order.newBuilder().orderId("123").build();
    var od = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");

    order.addOrderPayment(od);

    assertEquals(1, order.getPayments().getPaymentsCount());
    assertEquals(1, order.getMetadata().getEntityVersion());

    var totals = order.getTotals();

    assertEquals(BigDecimal.ONE, totals.getChangeDue().getAmount());
  }

  @Test
  public void addMultipleOrderPaymentsOkay()
  {
    var order = Order.newBuilder().orderId("123").build();
    var od1 = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    var od2 = createDummyOrderPayment("n2", BigDecimal.valueOf(2), "t2");

    order.addOrderPayment(od1);
    order.addOrderPayment(od2);

    assertEquals(2, order.getPayments().getPaymentsCount());
    assertEquals(1, order.getMetadata().getEntityVersion());

    var totals = order.getTotals();

    assertEquals(BigDecimal.valueOf(3), totals.getChangeDue().getAmount());  }

  @Test
  public void addSameOrderPaymentTwiceFails()
  {
    var order = Order.newBuilder().orderId("123").build();
    var od1 = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    var od2 = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");

    order.addOrderPayment(od1);
    assertThrows(EcpException.class, () -> order.addOrderPayment(od2));
  }

  @Test
  public void submitOrder()
  {
    var order = Order.newBuilder().orderId("123").build();

    var orderItem = createDummyOrderItem("item",BigDecimal.valueOf(5),BigDecimal.valueOf(2));
    order.addOrderItem(orderItem);

    var orderPayment = createDummyOrderPayment("payment", BigDecimal.valueOf(10),"t1");
    order.addOrderPayment(orderPayment);

    order.submitOrder();

    assertEquals(OrderStateEnum.COMPLETED, order.getOrderState());
  }

  @Test
  public void submitOrderNotPaid()
  {
    var orderPayment = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    var orderPayments = new OrderPayments();
    orderPayments.addPayment(orderPayment);
    var order = Order.newBuilder()
            .orderId("123")
            .payments(orderPayments)
            .totals(OrderTotal.newBuilder()
                    .amount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
                    .paidAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(9)))
                    .build())
            .build();

    assertThrows(EcpException.class, order::submitOrder);
  }

  @Test
  public void submitOrderAlreadyFinalized()
  {
    var order = Order.newBuilder().orderId("123").orderState(OrderStateEnum.COMPLETED).build();
    assertThrows(EcpException.class, order::submitOrder);
  }

  @Test
  public void setItemsNull()
  {
    assertThrows(RuntimeException.class, () -> Order.newBuilder()
            .orderId("123")
            .items(null)
            .build());
  }

  @Test
  public void setItems()
  {
    var items = new OrderItems();

    var order = Order.newBuilder()
            .orderId("123")
            .items(items)
            .build();

    assertEquals(items, order.getItems());
  }

  @Test
  public void setPaymentsNull()
  {
    assertThrows(RuntimeException.class, () -> Order.newBuilder()
            .orderId("123")
            .payments(null).build());
  }

  @Test
  public void setPayments()
  {
    var payments = new OrderPayments();
    var order = Order.newBuilder().orderId("123").payments(payments).build();

    assertEquals(payments, order.getPayments());
  }

  @Test
  public void setMetadataNull()
  {
    assertThrows(RuntimeException.class, () -> Order.newBuilder()
            .orderId("123")
            .metadata(null).build());
  }

  @Test
  public void setMetadata()
  {
    var metadata = Metadata.newBuilder().build();
    var order = Order.newBuilder()
            .orderId("123")
            .metadata(metadata)
            .build();

    assertEquals(metadata, order.getMetadata());
  }

  @Test
  public void setTotalsNull()
  {
    assertThrows(RuntimeException.class, () -> Order.newBuilder()
            .orderId("123")
            .totals(null)
            .build());
  }

  @Test
  public void setTotals()
  {
    var totals = OrderTotal.newBuilder().build();
    var order = Order.newBuilder()
            .orderId("123")
            .totals(totals)
            .build();

    assertEquals(totals, order.getTotals());
  }

  @Test
  public void setAttributesNull()
  {
    assertThrows(RuntimeException.class, () -> Order.newBuilder()
            .orderId("123")
            .attributes(null)
            .build());
  }

  @Test
  public void testSetAttributes()
  {
    var map = new HashMap<String, Object>();
    var order = Order.newBuilder()
            .orderId("123")
            .attributes(map).build();

    assertEquals(map, order.getAttributes());
  }

  @Test
  public void setOrderStateNull()
  {
    assertThrows(RuntimeException.class, () -> Order.newBuilder()
            .orderId("123")
            .orderState(null)
            .build());
  }

  @Test
  public void setOrderState()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.SUBMITTED)
            .build();

    assertEquals(OrderStateEnum.SUBMITTED, order.getOrderState());
  }

  @Test
  public void voidItemToFinalizedOrder()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    assertThrows(EcpException.class, () -> order.voidOrderItem(orderItemId));
  }

  @Test
  public void voidItem()
  {
    var orderItemId = new OrderItemId("n1");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(item);

    assertNotNull(order);

    assertEquals(BigDecimal.ONE, order.getItems().getItemById(item.getId()).getQuantity());

    item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    assertFalse(item.isVoided());

    order.voidOrderItem(orderItemId);

    assertNotNull(order);
    assertTrue(order.getItems().getItemById(orderItemId).isVoided());
  }

  @Test
  public void changeItemQuantityToFinalizedOrder()
  {
    var orderItemId = new OrderItemId("444");

    var orderItem = OrderItem.newBuilder()
            .orderItemId("444")
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .voided(false)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .items(items)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantityNegativeValue()
  {
    var orderItemId = new OrderItemId("444");

    var orderItem = OrderItem.newBuilder()
            .orderItemId("444")
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .voided(false)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .items(items)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.valueOf(-10)));
  }

  @Test
  public void changeItemQuantityItemAlreadyVoided()
  {
    var orderItemId = new OrderItemId("444");

    var orderItem = OrderItem.newBuilder()
            .orderItemId("444")
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").build())
            .voided(true)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .items(items)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.TEN));

  }

  @Test
  public void changeItemQuantityItemNotPresent()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    assertThrows(NotFoundException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.TEN));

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
  public void changeItemQuantity()
  {
    var orderItemId = new OrderItemId("n1");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(item);

    assertNotNull(order);

    assertEquals(BigDecimal.ONE, order.getItems().getItemById(item.getId()).getQuantity());

    item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    order.changeItemQuantity(orderItemId, BigDecimal.valueOf(2));

    assertNotNull(order);
    assertEquals(BigDecimal.valueOf(2), order.getItems().getItemById(item.getId()).getQuantity());
    assertEquals(2, order.getTotals().getItemCount());
  }

  private OrderItem createDummyOrderItem(String orderItemId, BigDecimal unitPrice, BigDecimal quantity)
  {
    return createDummyOrderItem(orderItemId, unitPrice, quantity, false);
  }

  private OrderItem createDummyOrderItem(String orderItemId, BigDecimal unitPrice, BigDecimal quantity, boolean voided)
  {
    return OrderItem.newBuilder()
            .orderItemId(orderItemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("item").quantityChangeAllowed(true).build())
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), unitPrice))
            .quantity(quantity)
            .voided(voided)
            .build();
  }

  private OrderPayment createDummyOrderPayment(String orderPaymentId, BigDecimal authorizedAmount, String tenderId)
  {
    return OrderPayment.newBuilder()
            .orderPaymentId(orderPaymentId)
            .authorizedAmount(new CurrencyAmount(Currency.getInstance("EUR"), authorizedAmount))
            .tender(Tender.newBuilder().tenderId(tenderId).build())
            .build();
  }

}
