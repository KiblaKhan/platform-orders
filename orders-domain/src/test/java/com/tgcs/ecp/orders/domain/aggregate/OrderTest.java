package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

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
    order.setItems(null);
    assertNotNull(order.getItems());
  }

  @Test
  public void setPaymentsNull()
  {
    var order = new Order(new OrderId("123"));
    order.setPayments(null);
    assertNotNull(order.getPayments());
  }

  @Test
  public void setMetadataNull()
  {
    var order = new Order(new OrderId("123"));
    order.setMetadata(null);
    assertNotNull(order.getMetadata());
  }

  @Test
  public void setTotalsNull()
  {
    var order = new Order(new OrderId("123"));
    order.setTotals(null);
    assertNotNull(order.getTotals());
  }

  @Test
  public void setAttributesNull()
  {
    var order = new Order(new OrderId("123"));
    order.setAttributes(null);
    assertNotNull(order.getAttributes());
  }

  private OrderItem createDummyOrderItem(String orderItemId, BigDecimal unitPrice, BigDecimal quantity)
  {
    return new OrderItem(new OrderItemId(orderItemId))
        .setItem(new CatalogItem().setItemId("item"))
        .setUnitPrice(new CurrencyAmount().setAmount(unitPrice).setCurrency(Currency.getInstance("EUR")))
        .setQuantity(quantity);
  }

}
