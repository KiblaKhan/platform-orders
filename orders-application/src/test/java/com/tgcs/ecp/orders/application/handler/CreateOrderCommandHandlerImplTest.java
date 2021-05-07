package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.mapper.mapstruct.OrderMapperMapstructImpl;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CreateOrderCommandHandlerImplTest extends BaseHandlerQueryTest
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
    when(service.createOrder(any())).thenReturn(new Order(new OrderId("123")));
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
