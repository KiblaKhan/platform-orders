package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.OrderState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {OrderFactoryImpl.class})
public class OrderFactoryImplTest
{
  @MockBean
  private StringIdGenerator stringIdGenerator;

  @Autowired
  private OrderFactoryImpl factory;

  @Test
  public void createOrderBasketTest()
  {
    var id = "123";
    var currency = Currency.getInstance("EUR");
    when(stringIdGenerator.generateId()).thenReturn(id);

    var order = factory.create(currency, OrderState.BASKET);

    assertNotNull(order);
    assertEquals(id, order.getId().toString());
    assertEquals(currency, order.getCurrency());
    assertEquals(OrderState.BASKET, order.getState());
  }

  @Test
  public void createOrderCheckoutTest()
  {
    var id = "123";
    var currency = Currency.getInstance("EUR");
    when(stringIdGenerator.generateId()).thenReturn(id);

    var order = factory.create(currency, OrderState.CHECKOUT);

    assertNotNull(order);
    assertEquals(id, order.getId().toString());
    assertEquals(currency, order.getCurrency());
    assertEquals(OrderState.CHECKOUT, order.getState());
  }

}
