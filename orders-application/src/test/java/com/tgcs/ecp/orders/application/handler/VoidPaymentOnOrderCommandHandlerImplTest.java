package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.api.command.VoidPaymentOnOrderCommand;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.testhelpers.OrderForTestFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class VoidPaymentOnOrderCommandHandlerImplTest extends BaseHandlerTest
{

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private VoidPaymentOnOrderCommandHandlerImpl handler;

  @Test
  public void voidPaymentFailedOnOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = VoidPaymentOnOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .orderPaymentId("456")
            .build();

    assertThrows(NotFoundException.class, () -> handler.execute(request));
  }

  @Test
  public void voidPaymentOkayTest()
  {
    var order = OrderForTestFactory.createOrderWithPayment();

    OrderPayment payment = order.getPayments().getPayments().get(0);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(order));
    when(repository.save(any())).then(returnsFirstArg());

    var request = VoidPaymentOnOrderCommand.builder()
            .orderId(order.getId().getValue())
            .entityVersion(1)
            .orderPaymentId(payment.getId().getValue())
            .build();

    var response = handler.execute(request);

    assertNotNull(response);
    assertNotNull(response.getOrderDto());

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto.getPayments().get(0));

    var voidedPayment = orderDto.getPayments().get(0);
    assertEquals(payment.getId().getValue(), voidedPayment.getOrderPaymentId());
    assertEquals(payment.getAuthorizedAmount().getAmount(), voidedPayment.getAuthorizedAmount().getAmount());
    assertTrue(voidedPayment.getVoided());
  }

  @Test
  public void voidPaymentNotInOrderThrowsNotFoundTest()
  {
    var order = OrderForTestFactory.createOrderWithPayment();

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(order));
    when(repository.save(any())).then(returnsFirstArg());

    var request = VoidPaymentOnOrderCommand.builder()
        .orderId(order.getId().getValue())
        .entityVersion(1)
        .orderPaymentId("FakeId")
        .build();

    assertThrows(NotFoundException.class, () -> handler.execute(request));

  }



}
