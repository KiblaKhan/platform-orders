package com.tgcs.ecp.orders.domain.exception;

import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class UnknownOrderItemExceptionTest
{
  @Test
  public void createUnknownOrderItemExceptionTest()
  {
    var ex1 = new UnknownOrderItemException();
    assertNotNull(ex1.getTextMessage());
    assertNull(ex1.getCause());
    assertNotNull(ex1.getMessage());

    var ex2 = new UnknownOrderItemException(OrdersText.orderVoidItemNotPresent(), new IllegalArgumentException());
    assertNotNull(ex2.getTextMessage());
    assertNotNull(ex2.getCause());
    assertNotNull(ex2.getMessage());

    var ex3 = new UnknownOrderItemException(OrdersText.orderVoidItemNotPresent());
    assertNotNull(ex3.getTextMessage());
    assertNull(ex3.getCause());
    assertNotNull(ex3.getMessage());

    var ex4 = new UnknownOrderItemException(new IllegalArgumentException());
    assertNotNull(ex4.getTextMessage());
    assertNotNull(ex4.getCause());
    assertNotNull(ex4.getMessage());
  }
}
