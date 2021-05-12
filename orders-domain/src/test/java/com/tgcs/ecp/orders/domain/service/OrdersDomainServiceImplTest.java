package com.tgcs.ecp.orders.domain.service;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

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
}
