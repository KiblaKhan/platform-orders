package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CreateOrderCommandHandlerImplTest extends BaseHandlerTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private CreateOrderCommandHandlerImpl handler;

  @Test
  public void createOrderTest()
  {
    Order order = Order.newBuilder().orderId("123").currency(currencyEUR).build();
    when(repository.save(any())).thenReturn(order);

    var request = CreateOrderCommand
        .builder()
        .currencyCode(currencyEUR.getCurrencyCode())
        .build();

    var response = handler.execute(request);

    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals("123", orderDto.getOrderId());
    assertEquals(currencyEUR.getCurrencyCode(), order.getCurrency().getCurrencyCode());
  }
}
