package com.tgcs.ecp.orders.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

public class NotImplementedMethodTest
{

  @Test
  public void notImplementedMethods()
  {
    var service = new OrdersDomainServiceImpl();

    assertThrows(UnsupportedOperationException.class, () -> service.cancelOrder(anyString()));
    assertThrows(UnsupportedOperationException.class, () -> service.voidItemOnOrder(anyString(), anyInt(), anyString()));
    assertThrows(UnsupportedOperationException.class, () -> service.changeItemQuantity(anyString(), anyInt(), anyString(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.changeItemUnitPrice(anyString(), anyInt(), anyString(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.addPaymentToOrder(anyString(), anyInt(), any(), any()));
    assertThrows(UnsupportedOperationException.class, () -> service.voidPaymentOnOrder(anyString(), anyInt(), anyString()));
  }
}
