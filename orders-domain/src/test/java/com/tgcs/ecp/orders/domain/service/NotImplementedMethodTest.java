package com.tgcs.ecp.orders.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class NotImplementedMethodTest
{

  @Test
  public void notImplementedMethods()
  {
    var service = new OrdersDomainServiceImpl();

    assertThrows(UnsupportedOperationException.class, () -> service.cancelOrder(null));
    assertThrows(UnsupportedOperationException.class, () -> service.voidItemOnOrder(null, 0, null));
    assertThrows(UnsupportedOperationException.class, () -> service.changeItemQuantity(null, 0, null));
    assertThrows(UnsupportedOperationException.class, () -> service.changeItemUnitPrice(null, 0, null));
    assertThrows(UnsupportedOperationException.class, () -> service.addPaymentToOrder(null, 0, null, null));
    assertThrows(UnsupportedOperationException.class, () -> service.voidPaymentOnOrder(null, 0, null));
  }
}
