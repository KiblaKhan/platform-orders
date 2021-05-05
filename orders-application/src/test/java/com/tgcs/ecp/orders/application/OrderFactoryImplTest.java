package com.tgcs.ecp.orders.application;

import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {OrderFactoryImpl.class})
public class OrderFactoryImplTest
{
  @MockBean
  private OrdersRepository repository;

  @Autowired
  private OrderFactoryImpl factory;

  @Test
  public void createOrderTest()
  {
    var id = new OrderId("123");
    when(repository.generateId()).thenReturn(id);

    var order = factory.create();

    assertNotNull(order);
    assertEquals(id, order.getId());
  }
}
