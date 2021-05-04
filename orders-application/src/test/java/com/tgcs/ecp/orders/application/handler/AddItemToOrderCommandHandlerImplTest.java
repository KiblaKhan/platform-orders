package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@EnableAutoConfiguration
public class AddItemToOrderCommandHandlerImplTest
{
  @MockBean
  private OrdersDomainService service;

  @MockBean
  private OrdersRepository repository;

  @Autowired
  private OrderMapper mapper;

  @Autowired
  private AddItemToOrderCommandHandlerImpl handler;

  @Test
  public void executeTest()
  {
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = new CatalogItem();
    catalogItem.setItemId(itemId);

    OrderItem orderItem = new OrderItem(new OrderItemId("1"));
    orderItem.setItem(catalogItem);

    List<OrderItem> orderItemList = new ArrayList<>();
    orderItemList.add(orderItem);

    when(service.addItemToOrder(anyString(), anyInt(), any())).thenReturn(new Order(new OrderId(orderId)).setItems(orderItemList));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
            .builder().orderId(orderId).entityVersion(1).itemId(itemId)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
  }
}
