package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.SubmitOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class SubmitOrderCommandHandlerImplTest extends BaseHandlerTest
{
  @MockBean
  private OrdersDomainService service;

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private OrderMapper mapper;

  @Autowired
  private SubmitOrderCommandHandlerImpl handler;

  @Test
  public void submitOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = SubmitOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .build();

    assertThrows(RuntimeException.class, () -> handler.execute(request));
  }

  @Test
  public void submitOrderOkayTest()
  {
    String orderId = "123";

    when(repository.findById(any())).thenReturn(Optional.of(Order.newBuilder().orderId(new OrderId(orderId)).build()));
    when(service.submitOrder(any(), anyInt())).thenReturn(Order.newBuilder().orderId(new OrderId(orderId)).metadata(Metadata.newBuilder().entityVersion(2).build()).orderState(OrderStateEnum.COMPLETED).build());
    when(repository.save(any())).then(returnsFirstArg());

    var request = SubmitOrderCommand.builder()
            .orderId("123")
            .entityVersion(2)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(2, orderDto.getMetadata().getEntityVersion());
  }



}
