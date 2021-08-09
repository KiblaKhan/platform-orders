package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.domain.common.valueobjects.MultilingualText;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_DECIMAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @Test
  public void orderConstructorTest()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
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
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
    assertThrows(NullPointerException.class, () -> order.addOrderItem(null));
  }

  @Test
  public void addOrderItemToFinalizedOrder()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .currency(currencyEUR)
            .build();

    var od = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    assertThrows(EcpException.class, () -> order.addOrderItem(od));
  }

  @Test
  public void addSingleOrderItemOkay()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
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
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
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
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
    var od1 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);
    var od2 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(od1);
    assertThrows(EcpException.class, () -> order.addOrderItem(od2));
  }

  @Test
  public void addNullOrderPaymentThrows()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
    assertThrows(NullPointerException.class, () -> order.addOrderPayment(null));
  }

  @Test
  public void addOrderPaymentToFinalizedOrder()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .currency(currencyEUR)
            .build();

    var od = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");

    assertThrows(EcpException.class, () -> order.addOrderPayment(od));
  }

  @Test
  public void addSingleOrderPaymentOkay()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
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
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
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
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
    var od1 = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    var od2 = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");

    order.addOrderPayment(od1);
    assertThrows(EcpException.class, () -> order.addOrderPayment(od2));
  }

  @Test
  public void acceptOrder()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).build();

    var orderItem = createDummyOrderItem("item",BigDecimal.valueOf(5),BigDecimal.valueOf(2));
    order.addOrderItem(orderItem);

    var orderPayment = createDummyOrderPayment("payment", BigDecimal.valueOf(10),"t1");
    order.addOrderPayment(orderPayment);

    order.acceptOrder();

    assertEquals(OrderStateEnum.COMPLETED, order.getOrderState());
  }

  @Test
  public void acceptOrderNotPaid()
  {
    var orderPayment = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    var orderPayments = new OrderPayments(currencyEUR);
    orderPayments.addPayment(orderPayment);
    var order = Order.newBuilder()
            .orderId("123")
            .currency(currencyEUR)
            .payments(orderPayments)
            .totals(OrderTotal.newBuilder()
                    .currency(currencyEUR)
                    .amount(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
                    .paidAmount(new CurrencyAmount(currencyEUR, BigDecimal.valueOf(9)))
                    .build())
            .build();

    assertThrows(EcpException.class, order::acceptOrder);
  }

  @Test
  public void acceptOrderAlreadyFinalized()
  {
    var order = Order.newBuilder().orderId("123").orderState(OrderStateEnum.COMPLETED).currency(currencyEUR).build();
    assertThrows(EcpException.class, order::acceptOrder);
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
    var items = new OrderItems(currencyEUR);

    var order = Order.newBuilder()
            .orderId("123")
            .items(items)
            .currency(currencyEUR)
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
    var payments = new OrderPayments(currencyEUR);
    var order = Order.newBuilder().orderId("123").payments(payments).currency(currencyEUR).build();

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
            .currency(currencyEUR)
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
    var totals = OrderTotal.newBuilder().currency(currencyEUR).build();
    var order = Order.newBuilder()
            .orderId("123")
            .totals(totals)
            .currency(currencyEUR)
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
            .attributes(map)
            .currency(currencyEUR)
            .build();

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
            .orderState(OrderStateEnum.ACCEPTED)
            .currency(currencyEUR)
            .build();

    assertEquals(OrderStateEnum.ACCEPTED, order.getOrderState());
  }

  @Test
  public void voidItemToFinalizedOrder()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .currency(currencyEUR)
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
            .currency(currencyEUR)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(item);

    assertEquals(BigDecimal.ONE, order.getItems().getItemById(item.getId()).get().getQuantity());

    item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    assertFalse(item.isVoided());

    order.voidOrderItem(orderItemId);
    assertTrue(order.getItems().getItemById(orderItemId).get().isVoided());
  }

  @Test
  public void changeItemQuantityToFinalizedOrderTest()
  {
    var orderItemId = new OrderItemId("444");

    var orderItem = OrderItem.newBuilder()
            .orderItemId("444")
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .voided(false)
            .currency(currencyEUR)
            .build();

    var items = new OrderItems(currencyEUR);
    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .items(items)
            .currency(currencyEUR)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantity()
  {
    var orderItemId = new OrderItemId("n1");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .currency(currencyEUR)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(item);
    assertEquals(BigDecimal.ONE, order.getItems().getItemById(item.getId()).get().getQuantity());

    item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    order.changeItemQuantity(orderItemId, BigDecimal.valueOf(2));
    assertEquals(BigDecimal.valueOf(2), order.getItems().getItemById(item.getId()).get().getQuantity());
    assertEquals(2, order.getTotals().getItemCount());
  }

  @Test
  public void isOrderActiveTest()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.BASKET).build();
    assertTrue(order.isActive());

    order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.CHECKOUT).build();
    assertTrue(order.isActive());

    order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.COMPLETED).build();
    assertFalse(order.isActive());
  }

  @Test
  public void isOrderFinalizedTest()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.CANCELLED).build();
    assertThat(order.isFinalized()).isTrue();

    order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.COMPLETED).build();
    assertThat(order.isFinalized()).isTrue();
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
            .unitPrice(new CurrencyAmount(currencyEUR, unitPrice))
            .quantity(quantity)
            .voided(voided)
            .currency(currencyEUR)
            .build();
  }

  private OrderPayment createDummyOrderPayment(String orderPaymentId, BigDecimal authorizedAmount, String tenderId)
  {
    return OrderPayment.newBuilder()
            .orderPaymentId(orderPaymentId)
            .authorizedAmount(new CurrencyAmount(currencyEUR, authorizedAmount))
            .tender(Tender.newBuilder().tenderId(tenderId).build())
            .build();
  }

  @Test
  public void cancelOrderTest()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.BASKET).build();

    order.cancel();

    assertThat(order.isFinalized()).isTrue();
    assertThat(order.getOrderState()).isEqualByComparingTo(OrderStateEnum.CANCELLED);

    assertThatThrownBy(order::cancel).isInstanceOf(EcpException.class).hasMessageContaining("Impossible to cancel order, Order is in invalid state " +
            "CANCELLED.");
  }

  @Test
  public void cancelOrderPaymentNotVoidedTest()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.BASKET).build();

    var payment = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    order.addOrderPayment(payment);

    assertThatThrownBy(order::cancel).isInstanceOf(EcpException.class).hasMessageContaining("Impossible to cancel order, one or more payments are " +
            "not voided.");
  }

  @Test
  public void cancelOrderPaymentVoidedTest()
  {
    var order = Order.newBuilder().orderId("123").currency(currencyEUR).orderState(OrderStateEnum.BASKET).build();

    var payment = createDummyOrderPayment("n1", BigDecimal.ONE, "t1");
    order.addOrderPayment(payment);
    order.getPayments().voidOrderPayment(payment.getId());

    order.cancel();

    assertThat(order.getOrderState()).isEqualByComparingTo(OrderStateEnum.CANCELLED);
  }

  @Test
  public void voidPaymentToFinalizedOrderTest()
  {
    var orderPaymentId = new OrderPaymentId("444");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .currency(currencyEUR)
            .build();

    assertThatThrownBy(() -> order.voidOrderPayment(orderPaymentId)).isInstanceOf(EcpException.class);
  }

  @Test
  public void voidPaymentTest()
  {
    var orderPaymentId = new OrderPaymentId("n1");
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .currency(currencyEUR)
            .build();

    var orderPayment = createDummyOrderPayment("n1", BigDecimal.ONE, "tender");

    order.addOrderPayment(orderPayment);
    assertThat(order.getTotals().getPaidAmount().getAmount()).isEqualTo(BigDecimal.ONE);

    order.voidOrderPayment(orderPaymentId);
    assertThat(order.getPayments().getPaymentById(orderPaymentId).get().isVoided()).isTrue();
  }

  @Test
  public void addItemBlockedForSale()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .currency(currencyEUR)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("111")
            .catalogItem(CatalogItem.newBuilder()
                    .catalogItemId("item")
                    .quantityChangeAllowed(true)
                    .description(MultilingualText.newBuilder("coke").build())
                    .blockedForSale(true)
                    .build())
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    EcpException ecpException = assertThrows(EcpException.class, () -> order.addOrderItem(orderItem));

    assertThat(ecpException.getTextMessage().getDefaultMessage()).isEqualTo("Impossible to add ${OrderItemDescription}, item is blocked for sale.");
    assertThat(ecpException.getTextMessage().getKey().getCode()).isEqualTo("order-add-item-blocked-for-sale");
    assertThat(ecpException.getTextMessage().getPlaceholderValues().get("OrderItemDescription")).isEqualTo(MultilingualText.newBuilder("coke").build());
  }

  @Test
  public void addItemNegativePriceTest()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .currency(currencyEUR)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("111")
            .catalogItem(CatalogItem.newBuilder()
                    .catalogItemId("item")
                    .negativePrice(true)
                    .build())
            .quantity(BigDecimal.ONE)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .currency(currencyEUR)
            .build();

    order.addOrderItem(orderItem);
    assertThat(order.getTotals().getAmount().getAmount()).isEqualTo(BigDecimal.TEN.negate());
  }

  @Test
  public void addItemNegativePriceFlagNullPriceTest()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .currency(currencyEUR)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("111")
            .catalogItem(CatalogItem.newBuilder()
                    .catalogItemId("item")
                    .negativePrice(true)
                    .build())
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    order.addOrderItem(orderItem);
    assertThat(order.getTotals().getAmount().getAmount()).isEqualTo(BigDecimal.ZERO);
  }

  @Test
  public void payOrderNegativeTotalThrowsExceptionTest()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .currency(currencyEUR)
            .build();

    var orderItem = OrderItem.newBuilder()
            .orderItemId("111")
            .catalogItem(CatalogItem.newBuilder()
                    .catalogItemId("item")
                    .negativePrice(true)
                    .build())
            .quantity(BigDecimal.ONE)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .currency(currencyEUR)
            .build();

    order.addOrderItem(orderItem);
    var orderPayment = createDummyOrderPayment("n1", BigDecimal.ONE, "tender");

    EcpException ecpException = assertThrows(EcpException.class, () -> order.addOrderPayment(orderPayment));

    assertThat(ecpException.getTextMessage().getDefaultMessage()).isEqualTo("Impossible to pay order, the total is negative.");
    assertThat(ecpException.getTextMessage().getKey().getCode()).isEqualTo("order-total-negative");
  }
}
