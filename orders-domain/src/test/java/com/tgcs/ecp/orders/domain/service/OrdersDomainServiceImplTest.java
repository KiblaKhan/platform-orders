package com.tgcs.ecp.orders.domain.service;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrdersDomainServiceImplTest
{

  @Test
  public void createOrderOkay()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder().orderId(new OrderId("123")).build();
    order = service.createOrder(order);

    assertNotNull(order);
    assertEquals("123", order.getId().toString());
  }

  @Test
  public void createOrderNullException()
  {
    var service = new OrdersDomainServiceImpl();

    Order order = null;

    assertThrows(RuntimeException.class, () -> service.createOrder(order));
  }

  @Test
  public void addItemToOrderOkay()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder().orderId(new OrderId("123")).build();
    var od = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("item"))
            .quantity(BigDecimal.ONE)
            .build();

    var resultOrder = service.addItemToOrder(order, 1, od);

    assertEquals(order, resultOrder);
    assertEquals(1, resultOrder.getTotals().getItemCount());
  }

  @Test
  public void addItemToNullOrder()
  {
    var service = new OrdersDomainServiceImpl();

    var od = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("item"))
            .build();

    assertThrows(RuntimeException.class, () -> service.addItemToOrder(null, 1, od));
  }

  @Test
  public void addItemToOrderWithIncorrectVersion()
  {
    var service = new OrdersDomainServiceImpl();

    var od = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("item"))
            .build();
    var order = Order.newBuilder().orderId(new OrderId("123")).build();
    assertThrows(RuntimeException.class, () -> service.addItemToOrder(order, 5, od));
  }

  @Test
  public void addPaymentToOrderOkayTest()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder().orderId(new OrderId("123")).build();

    var od = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("item"))
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(5)))
            .quantity(BigDecimal.valueOf(2))
            .build();

    var resultOrder = service.addItemToOrder(order, 1, od);

    var orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId("payment"))
            .authorizedAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(5)))
            .build();

    resultOrder = service.addPaymentToOrder(resultOrder, 2, orderPayment);

    assertEquals(order, resultOrder);
    assertNotNull(resultOrder.getPayments().getPaymentById(new OrderPaymentId("payment")));

    var resultPayment = resultOrder.getPayments().getPaymentById(new OrderPaymentId("payment"));

    assertNotNull(resultPayment.getAuthorizedAmount());

    assertEquals(BigDecimal.valueOf(5), resultPayment.getAuthorizedAmount().getAmount());
    assertEquals(BigDecimal.valueOf(-5), resultOrder.getTotals().getChangeDue().getAmount());
  }

  @Test
  public void addPaymentToNullOrder()
  {
    var service = new OrdersDomainServiceImpl();

    var od = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId("payment"))
            .build();

    assertThrows(RuntimeException.class, () -> service.addPaymentToOrder(null, 1, od));
  }

  @Test
  public void addPaymentToOrderWithIncorrectVersion()
  {
    var service = new OrdersDomainServiceImpl();

    var od = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId("payment"))
            .build();

    var order = Order.newBuilder().orderId(new OrderId("123")).build();
    assertThrows(RuntimeException.class, () -> service.addPaymentToOrder(order, 5, od));
  }

  @Test
  public void submitOrderTest()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder().orderId(new OrderId("123")).build();

    var od = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("item"))
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(5)))
            .quantity(BigDecimal.valueOf(2))
            .build();

    var resultOrder = service.addItemToOrder(order, 1, od);

    var orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId("payment"))
            .authorizedAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(15)))
            .build();

    resultOrder = service.addPaymentToOrder(resultOrder, 2, orderPayment);

    var submittedOrder = service.submitOrder(resultOrder, 3);

    assertEquals(order, submittedOrder);

    assertNotNull(submittedOrder);
    assertEquals(OrderStateEnum.COMPLETED, submittedOrder.getOrderState());
  }

  @Test
  public void submitNullOrderTest()
  {
    var service = new OrdersDomainServiceImpl();

    Order order = null;

    assertThrows(RuntimeException.class, () -> service.submitOrder(order, 1));
  }

  @Test
  public void submitOrderWithIncorrectVersionTest()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder().orderId(new OrderId("123")).build();

    assertThrows(RuntimeException.class, () -> service.submitOrder(order, 999));
  }

  @Test
  public void submitOrderWithoutPaymentsTest()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder()
            .orderId(new OrderId("123"))
            .totals(OrderTotal.newBuilder()
                    .netAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
                    .build())
            .build();

    assertThrows(RuntimeException.class, () -> service.submitOrder(order, 1));
  }

  @Test
  public void submitOrderAlreadyFinalizedTest()
  {
    var service = new OrdersDomainServiceImpl();

    var order = Order.newBuilder().orderId(new OrderId("123")).orderState(OrderStateEnum.COMPLETED).build();

    assertThrows(RuntimeException.class, () -> service.submitOrder(order, 1));
  }

}
