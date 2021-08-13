package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.MissingInputException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.items.domain.valueobjects.ItemLink;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.valueobjects.OrderItemInputAttributes;
import com.tgcs.ecp.orders.model.EntryMethodDto;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class AddItemToOrderCommandHandlerImplTest extends BaseHandlerTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @MockBean
  private OrdersRepository repository;

  @MockBean
  private ItemService itemService;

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
    var unitPrice = new CurrencyAmount(currencyEUR, BigDecimal.TEN);

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.ONE))
            .build();

    when(itemService.getItem(itemId)).thenReturn(catalogItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
            .builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .quantity(BigDecimal.ONE)
            .skuId(itemId)
            .inputAttributes(new HashMap<>())
            .entryMethod(EntryMethodDto.SCANNED)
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
  public void addItemToOrderByIdSetEntryDataTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";
    CatalogItem catalogItem = CatalogItem
        .newBuilder()
        .catalogId(catalogId)
        .catalogItemId(itemId)
        .quantityChangeAllowed(true)
        .aliases(Arrays.asList("alias1", "alias2"))
        .unitPrice(new CurrencyAmount(currencyEUR, BigDecimal.ONE))
        .build();

    when(itemService.getItem("alias1")).thenReturn(catalogItem);
    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
        .builder()
        .orderId(orderId)
        .entityVersion(1)
        .itemId("alias1")
        .quantity(BigDecimal.ONE)
        .entryMethod(EntryMethodDto.SCANNED)
        .build();

    var response = handler.execute(request);
    assertNotNull(response);
    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertNotNull(orderDto.getItems());
    assertEquals(1, orderDto.getItems().size());
    assertEquals("alias1", orderDto.getItems().get(0).getEntryData());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
  }

  @Test
  public void addItemWithLinkedItemTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String orderId = "123";
    String itemId1 = "1";
    String itemId2 = "2";

    List<ItemLink> linkedItemsList = new ArrayList<>();
    var itemLink = ItemLink.newBuilder().catalogItemId(itemId2).build();
    linkedItemsList.add(itemLink);

    CatalogItem catalogItem1 = CatalogItem
            .newBuilder()
            .catalogId(catalogId1)
            .catalogItemId(itemId1)
            .linkedItems(linkedItemsList)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    CatalogItem catalogItem2 = CatalogItem
            .newBuilder()
            .catalogId(catalogId2)
            .catalogItemId(itemId2)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    when(itemService.getItem(itemId1)).thenReturn(catalogItem1);
    when(itemService.getItem(itemId2)).thenReturn(catalogItem2);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
            .builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId1)
            .quantity(BigDecimal.ONE)
            .skuId(itemId1)
            .entryMethod(EntryMethodDto.SCANNED)
            .inputAttributes(new HashMap<>())
            .build();

    var response = handler.execute(request);
    assertNotNull(response);

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId1, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(itemId1, orderDto.getItems().get(0).getEntryData());
    assertEquals(itemId2, orderDto.getItems().get(1).getItem().getItemId());
    assertEquals(itemId2, orderDto.getItems().get(1).getEntryData());
    assertEquals(orderDto.getItems().get(0).getOrderItemId(), orderDto.getItems().get(1).getParentOrderItemId());
  }

  @Test
  public void addItemWithMoreLinkedItemsTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String catalogId3 = "68";
    String catalogId4 = "69";
    String orderId = "123";
    String itemId1 = "1";
    String itemId2 = "2";
    String itemId3 = "3";
    String itemId4 = "4";

    List<ItemLink> linkedItemsList1 = new ArrayList<>();
    linkedItemsList1.add(ItemLink.newBuilder().catalogItemId(itemId2).build());
    linkedItemsList1.add(ItemLink.newBuilder().catalogItemId(itemId3).build());
    linkedItemsList1.add(ItemLink.newBuilder().catalogItemId(itemId4).build());

    List<ItemLink> linkedItemsList2 = new ArrayList<>();
    linkedItemsList2.add(ItemLink.newBuilder().catalogItemId(itemId4).build());

    List<ItemLink> linkedItemsList3 = new ArrayList<>();
    linkedItemsList3.add(ItemLink.newBuilder().catalogItemId(itemId4).build());

    CatalogItem catalogItem1 = CatalogItem
            .newBuilder()
            .catalogId(catalogId1)
            .catalogItemId(itemId1)
            .linkedItems(linkedItemsList1)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    CatalogItem catalogItem2 = CatalogItem
            .newBuilder()
            .catalogId(catalogId2)
            .catalogItemId(itemId2)
            .linkedItems(linkedItemsList2)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    CatalogItem catalogItem3 = CatalogItem
            .newBuilder()
            .catalogId(catalogId3)
            .catalogItemId(itemId3)
            .linkedItems(linkedItemsList3)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    CatalogItem catalogItem4 = CatalogItem
            .newBuilder()
            .catalogId(catalogId4)
            .catalogItemId(itemId4)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    when(itemService.getItem(itemId1)).thenReturn(catalogItem1);
    when(itemService.getItem(itemId2)).thenReturn(catalogItem2);
    when(itemService.getItem(itemId3)).thenReturn(catalogItem3);
    when(itemService.getItem(itemId4)).thenReturn(catalogItem4);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
            .builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId1)
            .quantity(BigDecimal.ONE)
            .skuId(itemId1)
            .entryMethod(EntryMethodDto.SCANNED)
            .inputAttributes(new HashMap<>())
            .build();

    var response = handler.execute(request);
    assertNotNull(response);

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId1, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(itemId1, orderDto.getItems().get(0).getEntryData());
    assertEquals(itemId2, orderDto.getItems().get(1).getItem().getItemId());
    assertEquals(itemId2, orderDto.getItems().get(1).getEntryData());
    assertEquals(orderDto.getItems().get(0).getOrderItemId(), orderDto.getItems().get(1).getParentOrderItemId());
    assertEquals(itemId4, orderDto.getItems().get(2).getItem().getItemId());
    assertEquals(itemId4, orderDto.getItems().get(2).getEntryData());
    assertEquals(orderDto.getItems().get(1).getOrderItemId(), orderDto.getItems().get(2).getParentOrderItemId());
    assertEquals(itemId3, orderDto.getItems().get(3).getItem().getItemId());
    assertEquals(itemId3, orderDto.getItems().get(3).getEntryData());
    assertEquals(orderDto.getItems().get(0).getOrderItemId(), orderDto.getItems().get(3).getParentOrderItemId());
    assertEquals(itemId4, orderDto.getItems().get(4).getItem().getItemId());
    assertEquals(itemId4, orderDto.getItems().get(4).getEntryData());
    assertEquals(orderDto.getItems().get(3).getOrderItemId(), orderDto.getItems().get(4).getParentOrderItemId());
    assertEquals(itemId4, orderDto.getItems().get(5).getItem().getItemId());
    assertEquals(itemId4, orderDto.getItems().get(5).getEntryData());
    assertEquals(orderDto.getItems().get(0).getOrderItemId(), orderDto.getItems().get(5).getParentOrderItemId());
    assertEquals(6, orderDto.getItems().size());
  }

  @Test
  public void addItemWithNestedParentChildTest()
  {
    String catalogId1 = "66";
    String catalogId2 = "67";
    String catalogId3 = "68";
    String orderId = "123";
    String itemId1 = "1";
    String itemId2 = "2";
    String itemId3 = "3";

    List<ItemLink> linkedItemsList1 = new ArrayList<>();
    linkedItemsList1.add(ItemLink.newBuilder().catalogItemId(itemId2).build());

    List<ItemLink> linkedItemsList2 = new ArrayList<>();
    linkedItemsList2.add(ItemLink.newBuilder().catalogItemId(itemId3).build());

    List<ItemLink> linkedItemsList3 = new ArrayList<>();
    linkedItemsList3.add(ItemLink.newBuilder().catalogItemId(itemId1).build());

    CatalogItem catalogItem1 = CatalogItem
            .newBuilder()
            .catalogId(catalogId1)
            .catalogItemId(itemId1)
            .linkedItems(linkedItemsList1)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    CatalogItem catalogItem2 = CatalogItem
            .newBuilder()
            .catalogId(catalogId2)
            .catalogItemId(itemId2)
            .linkedItems(linkedItemsList2)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    CatalogItem catalogItem3 = CatalogItem
            .newBuilder()
            .catalogId(catalogId3)
            .catalogItemId(itemId3)
            .linkedItems(linkedItemsList3)
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ONE))
            .build();

    when(itemService.getItem(itemId1)).thenReturn(catalogItem1);
    when(itemService.getItem(itemId2)).thenReturn(catalogItem2);
    when(itemService.getItem(itemId3)).thenReturn(catalogItem3);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = AddItemToOrderCommand
            .builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId1)
            .quantity(BigDecimal.ONE)
            .skuId(itemId1)
            .entryMethod(EntryMethodDto.SCANNED)
            .inputAttributes(new HashMap<>())
            .build();

    var response = handler.execute(request);
    assertNotNull(response);

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId1, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(itemId1, orderDto.getItems().get(0).getEntryData());
    assertEquals(itemId2, orderDto.getItems().get(1).getItem().getItemId());
    assertEquals(itemId2, orderDto.getItems().get(1).getEntryData());
    assertEquals(orderDto.getItems().get(0).getOrderItemId(), orderDto.getItems().get(1).getParentOrderItemId());
    assertEquals(itemId3, orderDto.getItems().get(2).getItem().getItemId());
    assertEquals(itemId3, orderDto.getItems().get(2).getEntryData());
    assertEquals(orderDto.getItems().get(1).getOrderItemId(), orderDto.getItems().get(2).getParentOrderItemId());
    assertEquals(3, orderDto.getItems().size());
    assertThat(orderDto.getItems().get(0).getEntryData()).isEqualTo(itemId1);
    assertThat(orderDto.getItems().get(0).getEntryMethod()).isEqualTo(EntryMethodDto.SCANNED);
    assertThat(orderDto.getItems().get(1).getEntryData()).isEqualTo(itemId2);
    assertThat(orderDto.getItems().get(1).getEntryMethod()).isEqualTo(EntryMethodDto.AUTOMATIC);
    assertThat(orderDto.getItems().get(2).getEntryData()).isEqualTo(itemId3);
    assertThat(orderDto.getItems().get(2).getEntryMethod()).isEqualTo(EntryMethodDto.AUTOMATIC);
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

    when(itemService.getItem(itemId)).thenReturn(catalogItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var inputAttributes = new HashMap<String, String>();

    inputAttributes.put(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue(), "6.66");

    var request = AddItemToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .skuId(itemId)
            .quantity(BigDecimal.ONE)
            .inputAttributes(inputAttributes)
            .entryMethod(EntryMethodDto.SCANNED)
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

    when(itemService.getItem(itemId)).thenReturn(catalogItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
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

    when(itemService.getItem(itemId)).thenReturn(catalogItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).currency(currencyEUR).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var inputAttributes = new HashMap<String, String>();

    inputAttributes.put("mammamia", "ciao");

    var request = AddItemToOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .itemId(itemId)
            .skuId(itemId)
            .quantity(BigDecimal.ONE)
            .inputAttributes(inputAttributes)
            .entryMethod(EntryMethodDto.SCANNED)
            .build();

    MissingInputException exception = assertThrows(MissingInputException.class, () -> handler.execute(request));
    assertEquals(OrdersText.priceRequiredUserMessage(), exception.getMissingInputs().get(OrderItemInputAttributes.InputAttributesKeys.UNIT_PRICE.getValue()).getPrompt());
  }

}
