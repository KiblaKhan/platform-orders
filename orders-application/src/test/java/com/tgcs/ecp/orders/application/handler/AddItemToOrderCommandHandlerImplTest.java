package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.MissingInputException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class AddItemToOrderCommandHandlerImplTest extends BaseHandlerTest
{
  @MockBean
  private OrdersRepository repository;

  @MockBean
  private OrderItemFactory orderItemFactory;

  @Autowired
  private AddItemToOrderCommandHandlerImpl handler;

  @Test
  public void addItemToOrderFailedOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = AddItemToOrderCommand
        .builder().orderId("123").entityVersion(1).itemId("item1").quantity(BigDecimal.ONE)
        .build();

    assertThrows(EcpException.class, () -> handler.execute(request));
  }

  @Test
  public void addItemToOrderOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";
    var unitPrice = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN);

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .unitPrice(unitPrice)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId("1")
            .catalogItem(catalogItem)
            .entryData(itemId)
            .build();

    when(orderItemFactory.create(any(), any(), any(), any(), any())).thenReturn(orderItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
            .builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .quantity(BigDecimal.ONE)
            .skuId(itemId)
            .inputAttributes(new HashMap<>())
            .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(itemId, orderDto.getItems().get(0).getEntryData());
  }

  @Test
  public void addItemToOrderPriceRequiredOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .priceEntryRequired(true)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId("1")
            .catalogItem(catalogItem)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(6.66)))
            .build();

    when(orderItemFactory.create(any(), any(), any(), any(), any())).thenReturn(orderItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var inputAttributes = new HashMap<String, String>();

    inputAttributes.put(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue(), "6.66");

    var request = AddItemToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .quantity(BigDecimal.ONE)
            .inputAttributes(inputAttributes)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(BigDecimal.valueOf(6.66), orderDto.getItems().get(0).getUnitPrice());

  }

  @Test
  public void addItemToOrderPriceRequiredInputAttributesNotOkay()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .priceEntryRequired(true)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId("1")
            .catalogItem(catalogItem)
            .entryData(itemId)
            .build();

    when(orderItemFactory.create(any(), any(), any(), any(), any())).thenReturn(orderItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var inputAttributes = new HashMap<String, String>();

    inputAttributes.put(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue(), "ciao");

    var request = AddItemToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .quantity(BigDecimal.ONE)
            .inputAttributes(inputAttributes)
            .build();

    assertThrows(EcpException.class, () -> handler.execute(request));
  }

  @Test
  public void addItemToOrderPriceRequiredKeyNotPresentTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .priceEntryRequired(true)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId("1")
            .catalogItem(catalogItem)
            .entryData(itemId)
            .build();

    when(orderItemFactory.create(any(), any(), any(), any(), any())).thenReturn(orderItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var inputAttributes = new HashMap<String, String>();

    inputAttributes.put("mammamia", "ciao");

    var request = AddItemToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .quantity(BigDecimal.ONE)
            .inputAttributes(inputAttributes)
            .build();

    MissingInputException exception = assertThrows(MissingInputException.class, () -> handler.execute(request));
    assertEquals(OrdersText.priceRequiredUserMessage(), exception.getMissingInputs().get(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue()).getPrompt());

  }

}
