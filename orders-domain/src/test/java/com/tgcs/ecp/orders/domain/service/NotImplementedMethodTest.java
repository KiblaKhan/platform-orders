package com.tgcs.ecp.orders.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

public class NotImplementedMethodTest
{

  @Test
  public void notImplementedMethods()
  {
    var service = new OrdersDomainServiceImpl();

    assertThrows(UnsupportedOperationException.class, () -> service.cancelOrder(any()));
    assertThrows(UnsupportedOperationException.class, () -> service.voidItemOnOrder(any(), anyInt(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.changeItemQuantity(any(), anyInt(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.changeItemUnitPrice(any(), anyInt(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.addPaymentToOrder(any(), anyInt(), any(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.voidPaymentOnOrder(any(), anyInt(), any()));
  }
}
