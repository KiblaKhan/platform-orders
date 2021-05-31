package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.orders.api.command.SubmitOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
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
  private OrdersRepository repository;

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

    assertThrows(NotFoundException.class, () -> handler.execute(request));
  }

  @Test
  public void submitOrderOkayTest()
  {
    String orderId = "123";

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = SubmitOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(1, orderDto.getMetadata().getEntityVersion());
  }
}
