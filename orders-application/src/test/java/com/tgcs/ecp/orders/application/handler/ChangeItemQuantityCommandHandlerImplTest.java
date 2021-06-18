package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

public class ChangeItemQuantityCommandHandlerImplTest extends BaseHandlerTest
{
  @MockBean
  private OrdersRepository repository;

  @MockBean
  private OrderItemFactory orderItemFactory;

  @Autowired
  private ChangeItemQuantityCommandHandlerImpl handler;

  // @Test
  // public

}
