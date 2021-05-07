package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderTest
{
  @Test
  public void orderConstructorTest()
  {
    var order = new Order(new OrderId("123"));
    assertEquals(new OrderId("123"), order.getId());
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
    var order = new Order(new OrderId("123"));
    assertThrows(IllegalArgumentException.class, () -> order.addOrderItem(null));
  }

  @Test
  public void addOrderItemToFinalizedOrder()
  {
    var order = new Order(new OrderId("123"))
        .setOrderState(OrderStateEnum.COMPLETED);
    var od = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    assertThrows(RuntimeException.class, () -> order.addOrderItem(od));
  }

  @Test
  public void addSingleOrderItemOkay()
  {
    var order = new Order(new OrderId("123"));
    var od = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(od);

    assertEquals(1, order.getItems().size());
    assertEquals(2, order.getMetadata().getEntityVersion());

    var totals = order.getTotals();

    assertEquals(BigDecimal.ONE, totals.getNetAmount().getAmount());
    assertEquals(1, totals.getItemCount());
  }

  @Test
  public void addMultipleOrderItemsOkay()
  {
    var order = new Order(new OrderId("123"));
    var od1 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);
    var od2 = createDummyOrderItem("n2", BigDecimal.valueOf(0.5), BigDecimal.valueOf(5));

    order.addOrderItem(od1);
    order.addOrderItem(od2);

    assertEquals(2, order.getItems().size());
    assertEquals(3, order.getMetadata().getEntityVersion());

    var totals = order.getTotals();

    assertEquals(BigDecimal.valueOf(3.5), totals.getNetAmount().getAmount());
    assertEquals(6, totals.getItemCount());
  }

  @Test
  public void addSameOrderItemTwiceFails()
  {
    var order = new Order(new OrderId("123"));
    var od1 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);
    var od2 = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(od1);
    assertThrows(RuntimeException.class, () -> order.addOrderItem(od2));
  }

  @Test
  public void setItemsNull()
  {
    var order = new Order(new OrderId("123"));
    assertThrows(RuntimeException.class, () -> order.setItems(null));
  }

  @Test
  public void setItems()
  {
    var order = new Order(new OrderId("123"));
    var items = new ArrayList<OrderItem>();

    order.setItems(items);
    assertEquals(items, order.getItems());
  }

  @Test
  public void setPaymentsNull()
  {
    var order = new Order(new OrderId("123"));
    assertThrows(RuntimeException.class, () -> order.setPayments(null));
  }

  @Test
  public void setPayments()
  {
    var order = new Order(new OrderId("123"));
    var payments = new ArrayList<OrderPayment>();

    order.setPayments(payments);
    assertEquals(payments, order.getPayments());
  }

  @Test
  public void setMetadataNull()
  {
    var order = new Order(new OrderId("123"));
    assertThrows(RuntimeException.class, () -> order.setMetadata(null));
  }

  @Test
  public void setMetadata()
  {
    var order = new Order(new OrderId("123"));

    var metadata = Metadata.newBuilder().build();
    order.setMetadata(metadata);

    assertEquals(metadata, order.getMetadata());
  }

  @Test
  public void setTotalsNull()
  {
    var order = new Order(new OrderId("123"));
    assertThrows(RuntimeException.class, () -> order.setTotals(null));
  }

  @Test
  public void setTotals()
  {
    var order = new Order(new OrderId("123"));
    var totals = OrderTotal.newBuilder().build();

    order.setTotals(totals);
    assertEquals(totals, order.getTotals());
  }

  @Test
  public void setAttributesNull()
  {
    var order = new Order(new OrderId("123"));
    assertThrows(RuntimeException.class, () -> order.setAttributes(null));
  }

  @Test
  public void testSetAttributes()
  {
    var order = new Order(new OrderId("123"));
    var map = new HashMap<String, Object>();

    order.setAttributes(map);

    assertEquals(map, order.getAttributes());
  }

  @Test
  public void setOrderStateNull()
  {
    var order = new Order(new OrderId("123"));
    assertThrows(RuntimeException.class, () -> order.setOrderState(null));
  }

  @Test
  public void setOrderState()
  {
    var order = new Order(new OrderId("123"));
    order.setOrderState(OrderStateEnum.SUBMITTED);

    assertEquals(OrderStateEnum.SUBMITTED, order.getOrderState());
  }

  private OrderItem createDummyOrderItem(String orderItemId, BigDecimal unitPrice, BigDecimal quantity)
  {
    return new OrderItem(new OrderItemId(orderItemId))
        .setItem(CatalogItem.newBuilder().itemId("item").build())
        .setUnitPrice(CurrencyAmount.newBuilder().amount(unitPrice).currency(Currency.getInstance("EUR")).build())
        .setQuantity(quantity);
  }

}
