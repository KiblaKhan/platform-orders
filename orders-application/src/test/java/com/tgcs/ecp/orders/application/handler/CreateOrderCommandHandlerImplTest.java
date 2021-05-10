package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CreateOrderCommandHandlerImplTest extends BaseQueryHandlerTest
{
  @MockBean
  private OrdersDomainService service;

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private OrderMapper mapper;

  @Autowired
  private CreateOrderCommandHandlerImpl handler;

  @Test
  public void createOrderTest()
  {
    when(service.createOrder(any())).thenReturn(Order.newBuilder().orderId(new OrderId("123")).build());
    when(repository.generateId()).thenReturn(new OrderId("123"));
    when(repository.save(any())).then(returnsFirstArg());

    var request = CreateOrderCommand
        .builder()
        .build();

    var response = handler.execute(request);

    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals("123", orderDto.getOrderId());
  }

}
