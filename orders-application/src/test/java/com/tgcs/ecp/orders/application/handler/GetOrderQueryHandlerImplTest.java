package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.query.GetOrderQuery;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class GetOrderQueryHandlerImplTest extends BaseQueryHandlerTest
{
  @MockBean
  private OrdersDomainService service;

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private OrderMapper mapper;

  @Autowired
  private GetOrderQueryHandlerImpl handler;

  @Test
  public void orderFoundTest()
  {
    when(repository.findById(any())).thenReturn(
        Optional.of(Order.newBuilder().orderId(new OrderId("123")).build()));

    var request = new GetOrderQuery
        .GetOrderQueryBuilder()
        .orderId("123")
        .build();

    var response = handler.execute(request);

    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals("123", orderDto.getOrderId());

  }

  @Test
  public void orderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(
        Optional.empty()
    );

    var request = new GetOrderQuery
        .GetOrderQueryBuilder()
        .orderId("123")
        .build();

    assertThrows(RuntimeException.class, () -> handler.execute(request));
  }

}
