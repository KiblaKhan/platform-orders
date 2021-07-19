package com.tgcs.ecp.orders.domain.exception;

import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class UnknownOrderPaymentExceptionTest
{
  @Test
  public void createUnknownOrderPaymentExceptionTest()
  {
    var ex1 = new UnknownOrderPaymentException(OrdersText.orderPaymentNotPresent(), new IllegalArgumentException());
    assertNotNull(ex1.getTextMessage());
    assertNotNull(ex1.getCause());
    assertNotNull(ex1.getMessage());

    var ex2 = new UnknownOrderPaymentException(OrdersText.orderPaymentNotPresent());
    assertNotNull(ex2.getTextMessage());
    assertNull(ex2.getCause());
    assertNotNull(ex2.getMessage());
  }
}
