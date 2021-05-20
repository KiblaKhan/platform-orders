package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.ids.CatalogId;
import com.tgcs.ecp.orders.domain.ids.ItemId;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AddItemToOrderCommandHandlerImplTest extends BaseHandlerTest
{
  @MockBean
  private OrdersDomainService service;

  @MockBean
  private OrdersRepository repository;

  @MockBean
  private OrderItemFactory orderItemFactory;

  @Autowired
  private OrderMapper mapper;

  @Autowired
  private AddItemToOrderCommandHandlerImpl handler;

  @Test
  public void addItemToOrderFailedOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = AddItemToOrderCommand
        .builder().orderId("123").entityVersion(1).itemId("item1").quantity(BigDecimal.ONE)
        .build();

    assertThrows(RuntimeException.class, () -> handler.execute(request));
  }

  @Test
  public void addItemToOrderOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(new CatalogId(catalogId))
            .itemId(new ItemId(itemId))
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(new OrderItemId("1"))
            .catalogItem(catalogItem)
            .build();

    when(orderItemFactory.create(anyString())).thenReturn(orderItem);

    OrderItems orderItemList = new OrderItems();
    orderItemList.addOrderItem(orderItem);

    when(repository.findById(any())).thenReturn(Optional.of(Order.newBuilder().orderId(new OrderId(orderId)).build()));
    when(service.addItemToOrder(any(), anyInt(), any())).thenReturn(Order.newBuilder().orderId(new OrderId(orderId)).items(orderItemList).build());
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
        .builder().orderId(orderId).entityVersion(1).itemId(itemId).quantity(BigDecimal.ONE)
        .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
  }
}
