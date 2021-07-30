package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.api.command.ChangeItemQuantityCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.testhelpers.OrderForTestFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class ChangeItemQuantityCommandHandlerImplTest extends BaseHandlerTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @MockBean
  private OrdersRepository repository;

  @Autowired
  private ChangeItemQuantityCommandHandlerImpl handler;

  @Test
  public void changeItemQuantityFailedOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = ChangeItemQuantityCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .orderItemId("456")
            .quantity(BigDecimal.TEN)
            .build();

    assertThrows(NotFoundException.class, () -> handler.execute(request));
  }

  @Test
  public void changeItemQuantityOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .quantityChangeAllowed(true)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItems orderItemList = new OrderItems(currencyEUR);
    orderItemList.addOrderItem(orderItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).items(orderItemList).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = ChangeItemQuantityCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .orderItemId(itemId)
            .quantity(BigDecimal.TEN)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(BigDecimal.TEN, orderDto.getItems().get(0).getQuantity());
  }

  @Test
  public void changeItemQuantityItemNotInOrderThrowsNotFoundTest()
  {
    Order order = OrderForTestFactory.createOrderWithItem("123", "1","66");

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(order));
    when(repository.save(any())).then(returnsFirstArg());

    var request = ChangeItemQuantityCommand.builder()
        .orderId("123")
        .entityVersion(1)
        .orderItemId("NotInOrderId")
        .quantity(BigDecimal.TEN)
        .build();

    assertThrows(NotFoundException.class, () -> handler.execute(request));

  }

  @Test
  public void changeItemQuantityLinkedItemsTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String catalogId3 = "68";
    String orderId = "123";
    String itemId1 = "1";
    String itemId2 = "2";
    String itemId3 = "3";

    CatalogItem catalogItem1 = CatalogItem
            .newBuilder()
            .catalogId(catalogId1)
            .catalogItemId(itemId1)
            .quantityChangeAllowed(true)
            .build();

    CatalogItem catalogItem2 = CatalogItem
            .newBuilder()
            .catalogId(catalogId2)
            .catalogItemId(itemId2)
            .quantityChangeAllowed(true)
            .build();

    CatalogItem catalogItem3 = CatalogItem
            .newBuilder()
            .catalogId(catalogId3)
            .catalogItemId(itemId3)
            .quantityChangeAllowed(true)
            .build();

    OrderItem orderItem1 = OrderItem.newBuilder()
            .orderItemId(itemId1)
            .catalogItem(catalogItem1)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItem orderItem2 = OrderItem.newBuilder()
            .orderItemId(itemId2)
            .parentOrderItemId(itemId1)
            .catalogItem(catalogItem2)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItem orderItem3 = OrderItem.newBuilder()
            .orderItemId(itemId3)
            .parentOrderItemId(itemId2)
            .catalogItem(catalogItem3)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItems orderItemList = new OrderItems(currencyEUR);
    orderItemList.addOrderItem(orderItem1);
    orderItemList.addOrderItem(orderItem2);
    orderItemList.addOrderItem(orderItem3);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).items(orderItemList).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = ChangeItemQuantityCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .orderItemId(itemId1)
            .quantity(BigDecimal.TEN)
            .build();

    var response = handler.execute(request);
    assertThat(response).isNotNull();

    var orderDto = response.getOrderDto();
    assertThat(orderDto).isNotNull();

    assertThat(orderDto.getOrderId()).isEqualTo(orderId);
    assertThat(orderDto.getItems().get(0).getItem().getItemId()).isEqualTo(itemId1);
    assertThat(orderDto.getItems().get(1).getItem().getItemId()).isEqualTo(itemId2);
    assertThat(orderDto.getItems().get(2).getItem().getItemId()).isEqualTo(itemId3);
    assertThat(orderDto.getItems().get(0).getQuantity()).isEqualTo(BigDecimal.TEN);
    assertThat(orderDto.getItems().get(1).getQuantity()).isEqualTo(BigDecimal.TEN);
    assertThat(orderDto.getItems().get(2).getQuantity()).isEqualTo(BigDecimal.TEN);
  }

  @Test
  public void changeQuantityLinkedItemFailChangeQuantityNotAllowedTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String orderId = "123";
    String itemId1 = "1";
    String itemId2 = "2";

    CatalogItem catalogItem1 = CatalogItem
            .newBuilder()
            .catalogId(catalogId1)
            .catalogItemId(itemId1)
            .quantityChangeAllowed(true)
            .build();

    CatalogItem catalogItem2 = CatalogItem
            .newBuilder()
            .catalogId(catalogId2)
            .catalogItemId(itemId2)
            .quantityChangeAllowed(true)
            .build();

    OrderItem orderItem1 = OrderItem.newBuilder()
            .orderItemId(itemId1)
            .catalogItem(catalogItem1)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItem orderItem2 = OrderItem.newBuilder()
            .orderItemId(itemId2)
            .parentOrderItemId(itemId1)
            .catalogItem(catalogItem2)
            .quantity(BigDecimal.ONE)
            .currency(currencyEUR)
            .build();

    OrderItems orderItemList = new OrderItems(currencyEUR);
    orderItemList.addOrderItem(orderItem1);
    orderItemList.addOrderItem(orderItem2);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).items(orderItemList).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = ChangeItemQuantityCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .orderItemId(itemId2)
            .quantity(BigDecimal.TEN)
            .build();

    assertThatThrownBy(() -> handler.execute(request)).isInstanceOf(EcpException.class).hasMessageContaining("Quantity cannot be changed for OrderItem.");
  }
}