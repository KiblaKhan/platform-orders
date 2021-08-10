package com.tgcs.ecp.orders.service;

import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.framework.common.exception.IdempotencyException;
import com.tgcs.ecp.framework.mapper.config.MapperMapStructAutoConfig;
import com.tgcs.ecp.items.api.client.http.config.ItemsClientGeneratedAutoConfig;
import com.tgcs.ecp.items.api.client.http.config.ItemsClientProperties;
import com.tgcs.ecp.items.api.command.CreateOrUpdateCatalogItemCommand;
import com.tgcs.ecp.items.api.command.CreateOrUpdateCatalogItemCommandResponse;
import com.tgcs.ecp.items.client.ItemsClient;
import com.tgcs.ecp.items.model.CatalogItemDto;
import com.tgcs.ecp.model.common.CurrencyAmountDto;
import com.tgcs.ecp.model.common.MetadataDto;
import com.tgcs.ecp.model.common.MultilingualTextDto;
import com.tgcs.ecp.orders.api.client.http.config.OrdersClientGeneratedAutoConfig;
import com.tgcs.ecp.orders.api.command.AcceptOrderCommand;
import com.tgcs.ecp.orders.api.command.AcceptOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.CancelOrderCommand;
import com.tgcs.ecp.orders.api.command.CancelOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.ChangeItemQuantityCommand;
import com.tgcs.ecp.orders.api.command.ChangeItemQuantityCommandResponse;
import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.api.command.CreateOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.VoidItemOnOrderCommand;
import com.tgcs.ecp.orders.api.command.VoidItemOnOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.VoidPaymentOnOrderCommand;
import com.tgcs.ecp.orders.api.command.VoidPaymentOnOrderCommandResponse;
import com.tgcs.ecp.orders.api.query.GetOrderQuery;
import com.tgcs.ecp.orders.api.query.GetOrderQueryResponse;
import com.tgcs.ecp.orders.client.OrdersClient;
import com.tgcs.ecp.orders.model.EntryMethodDto;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderStateDto;
import com.tgcs.ecp.spring.config.SpringAutoConfig;
import org.junit.Rule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import static com.tgcs.ecp.testing.EcpDockerImage.MONGO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.testcontainers.containers.Network.newNetwork;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {OrdersClientGeneratedAutoConfig.class, ItemsClientGeneratedAutoConfig.class, SpringAutoConfig.class,
    MapperMapStructAutoConfig.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class OrdersServiceApplicationIT
{
  private static final String mongoContainer = "mongodb";
  private static final String itemsAlias = "items-service";

  @Rule
  public static Network network = newNetwork();

  @Container()
  public static final MongoDBContainer mongo = new MongoDBContainer(MONGO.getDockerImageName())
      .withNetwork(network)
      .withNetworkAliases(mongoContainer);

  @Rule
  public static final GenericContainer itemsContainer = new GenericContainer("ghcr.io/tgcs-ecp/items:0.0.1-SNAPSHOT")
      .withExposedPorts(8080, 5005)
      .withEnv("JAVA_OPTS", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=0.0.0.0:5005")
      .withNetwork(network)
      .withNetworkAliases(itemsAlias);

  @Rule
  public static final GenericContainer appContainer = new GenericContainer("ghcr.io/tgcs-ecp/orders:0.0.1-SNAPSHOT")
      .withExposedPorts(8080, 5005)
      .withEnv("JAVA_OPTS", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=0.0.0.0:5005")
      .withNetwork(network);

  @Autowired
  private OrdersClient client;

  @Autowired
  private ItemsClient itemsClient;

  @Autowired
  private ItemsClientProperties itemProps;

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry)
  {
    mongo.waitingFor(Wait.forListeningPort());
    mongo.start();

    itemsContainer.addEnv("SPRING_DATA_MONGODB_HOST", mongoContainer);
    itemsContainer.addEnv("SPRING_PROFILES_ACTIVE", "noAuthentication");
    itemsContainer.addEnv("LOGGING_LEVEL_ROOT", "TRACE");
    itemsContainer.waitingFor(Wait.forHealthcheck());
    itemsContainer.start();

    appContainer.addEnv("SPRING_DATA_MONGODB_HOST", mongoContainer);
    appContainer.addEnv("SPRING_PROFILES_ACTIVE", "noAuthentication");
    appContainer.addEnv("ECP_ITEMS_CLIENT_ADDRESS", itemsAlias);
    appContainer.addEnv("LOGGING_LEVEL_ROOT", "TRACE");
    appContainer.waitingFor(Wait.forHealthcheck());
    appContainer.start();

    registry.add("ecp.orders.client.port", appContainer.getMappedPort(8080)::intValue);
    registry.add("ecp.items.client.port", itemsContainer.getMappedPort(8080)::intValue);
  }

  @Test
  public void basicOrderInteractionIT() throws Exception
  {
    var itemId = "111";

    addCatalogItem(itemId, false, new BigDecimal("1.50"));

    var newOrder = createNewOrder();

    var quantity = new BigDecimal(2);

    var orderWithItem = addItem(newOrder, itemId, quantity, itemId, EntryMethodDto.MANUAL);
    assertEquals(new BigDecimal("3.00"), orderWithItem.getItems().get(0).getAmount());
    assertEquals(itemId, orderWithItem.getItems().get(0).getEntryData());
    assertEquals(EntryMethodDto.MANUAL, orderWithItem.getItems().get(0).getEntryMethod());

    var retrievedOrder = getOrder(orderWithItem.getOrderId());

    var orderItemId = retrievedOrder.getItems().get(0).getOrderItemId();

    var orderWithChangedQuantity = changeItemQuantity(retrievedOrder, orderItemId, BigDecimal.valueOf(5));

    var voidingItem = "222";

    addCatalogItem(voidingItem, false, new BigDecimal("1.50"));

    retrievedOrder = addItem(orderWithChangedQuantity, voidingItem, quantity, null, EntryMethodDto.SCANNED);
    assertEquals(voidingItem, retrievedOrder.getItems().get(1).getEntryData());
    assertEquals(EntryMethodDto.SCANNED, retrievedOrder.getItems().get(1).getEntryMethod());

    var voidedOrderItemId = retrievedOrder.getItems().get(1).getOrderItemId();

    var OrderWithVoidedItem = voidItem(retrievedOrder, voidedOrderItemId);

    var tenderId = "EUR";
    var authorizedAmount = BigDecimal.TEN;

    var orderWithPayment = addPayment(OrderWithVoidedItem, tenderId, authorizedAmount);

    assertNotNull(orderWithPayment);

    var orderWithSecondPayment = addPayment(orderWithPayment, tenderId, authorizedAmount);

    assertNotNull(orderWithSecondPayment);

    var voidedOrderPaymentId = orderWithSecondPayment.getPayments().get(1).getOrderPaymentId();

    var orderWithVoidedPayment = voidPayment(orderWithSecondPayment, voidedOrderPaymentId);

    assertNotNull(orderWithVoidedPayment);

    var orderAccepted = acceptOrder(orderWithVoidedPayment);

    assertNotNull(orderAccepted);
  }

  @Test
  public void cancelOrderTest() throws Exception
  {
    var newOrder = createNewOrder();

    var cancelledOrder = cancelOrder(newOrder);
    assertThat(cancelledOrder.getState()).isEqualTo(OrderStateDto.CANCELLED);

    assertThatThrownBy(() -> cancelOrder(cancelledOrder)).isInstanceOf(ExecutionException.class).hasMessageContaining("Impossible to cancel order, " +
            "Order is in invalid state CANCELLED.");
  }

  @Test
  public void addOrderWithLinkedItems() throws Exception
  {
    var itemId = "333";
    addCatalogItem(itemId, false, new BigDecimal("1.50"));

    var itemWithLinkedItemsId = "444";
    addCatalogItemWithLinkedItems(itemWithLinkedItemsId, List.of(itemId));

    var newOrder = createNewOrder();
    var quantity = new BigDecimal(3);

    var orderWithItemWithLinkedItems = addItemWithLinkedItems(newOrder, itemWithLinkedItemsId, quantity, null,
            EntryMethodDto.SCANNED, List.of(itemId));

    assertEquals(EntryMethodDto.SCANNED, orderWithItemWithLinkedItems.getItems().get(0).getEntryMethod());
    assertEquals(EntryMethodDto.AUTOMATIC, orderWithItemWithLinkedItems.getItems().get(1).getEntryMethod());
    assertEquals(2, orderWithItemWithLinkedItems.getItems().size());
    assertEquals(orderWithItemWithLinkedItems.getItems().get(0).getOrderItemId(),
            orderWithItemWithLinkedItems.getItems().get(1).getParentOrderItemId());

    var orderWithChangedQuantity = changeItemQuantityWithLinkedItems(orderWithItemWithLinkedItems, orderWithItemWithLinkedItems.getItems().get(0).getOrderItemId(),
            BigDecimal.valueOf(5));
    assertThat(orderWithChangedQuantity.getItems().get(0).getQuantity()).isEqualTo(BigDecimal.valueOf(5));
    assertThat(orderWithChangedQuantity.getItems().get(1).getQuantity()).isEqualTo(BigDecimal.valueOf(5));

    var orderWithVoidedItem = voidItem(orderWithChangedQuantity, orderWithItemWithLinkedItems.getItems().get(0).getOrderItemId());
    assertThat(orderWithVoidedItem.getItems().get(0).getVoided()).isTrue();
    assertThat(orderWithVoidedItem.getItems().get(1).getVoided()).isTrue();
  }

  @Test
  public void orderInteractionFailuresIT() throws Exception
  {
    getOrderThatDoesNotExist();

    var newOrder = createNewOrder();

    addItemIdempotencyFailure(newOrder);

    var acceptedOrder = acceptOrder(newOrder);
    orderDoubleAcceptFailure(acceptedOrder);
  }

  private void addCatalogItem(final String catalogItemId, boolean negativePrice, BigDecimal price) throws ExecutionException, InterruptedException
  {
    var newCatalogItemDto = CatalogItemDto.builder()
        .catalogItemId(catalogItemId)
        .catalogId("CATALOG_1")
        .minimumQuantity(new BigDecimal("1"))
        .maximumQuantity(new BigDecimal("10000"))
        .quantityChangeAllowed(true)
        .salesUnitOfMeasure("EACH")
        .unitPrice(price)
        .negativePrice(negativePrice)
        .metadata(MetadataDto.builder()
            .creationTimestamp(OffsetDateTime.now())
            .modelVersion("0.0.1")
            .lastModificationUser("TOTO")
            .lastModificationTimestamp(OffsetDateTime.now())
            .build())
        .description(Map.of("default", MultilingualTextDto.builder().text("Item " + catalogItemId).languageCode("default").build()))
        .build();
    var createCommand = CreateOrUpdateCatalogItemCommand.builder().catalogItemDto(newCatalogItemDto).build();

    var createResponse = (CreateOrUpdateCatalogItemCommandResponse) itemsClient.dispatch(createCommand).get();

    assertNotNull(createResponse);
    var createdCatalogItemDto = createResponse.getCatalogItemDto();
    assertNotNull(createdCatalogItemDto);
    assertNotNull(createdCatalogItemDto.getMetadata());

  }

  private void addCatalogItemWithLinkedItems(final String catalogItemId, final List<String> linkedItems) throws ExecutionException,
          InterruptedException
  {
    var newCatalogItemDto = CatalogItemDto.builder()
            .catalogItemId(catalogItemId)
            .catalogId("CATALOG_1")
            .minimumQuantity(new BigDecimal("1"))
            .maximumQuantity(new BigDecimal("10000"))
            .quantityChangeAllowed(true)
            .salesUnitOfMeasure("EACH")
            .unitPrice(new BigDecimal("1.50"))
            .linkedItems(linkedItems)
            .metadata(MetadataDto.builder()
                    .creationTimestamp(OffsetDateTime.now())
                    .modelVersion("0.0.1")
                    .lastModificationUser("TOTO")
                    .lastModificationTimestamp(OffsetDateTime.now())
                    .build())
            .description(Map.of("default", MultilingualTextDto.builder().text("Item " + catalogItemId).languageCode("default").build()))
            .build();
    var createCommand = CreateOrUpdateCatalogItemCommand.builder().catalogItemDto(newCatalogItemDto).build();

    var createResponse = (CreateOrUpdateCatalogItemCommandResponse) itemsClient.dispatch(createCommand).get();

    assertNotNull(createResponse);
    var createdCatalogItemDto = createResponse.getCatalogItemDto();
    assertNotNull(createdCatalogItemDto);
    assertNotNull(createdCatalogItemDto.getMetadata());

  }

  private OrderDto createNewOrder() throws Exception
  {
    var createCommand = CreateOrderCommand.builder().currencyCode("EUR").build();

    var createResponse = (CreateOrderCommandResponse) client.dispatch(createCommand).get();

    assertNotNull(createResponse);
    var orderDto = createResponse.getOrderDto();
    assertNotNull(orderDto);
    assertNotNull(orderDto.getMetadata());

    return orderDto;
  }

  @Test
  private void orderDoubleAcceptFailure(OrderDto orderDto) throws Exception
  {
    var acceptOrderCommand = AcceptOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .build();

    try
    {
      client.dispatch(acceptOrderCommand).get();
      fail("Should have failed");
    } catch (ExecutionException exception)
    {
      assertTrue(exception.getCause() instanceof EcpException);
    }
  }

  private void addItemIdempotencyFailure(OrderDto orderDto) throws Exception
  {
    var addItemCommand = AddItemToOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .itemId("123")
        .entityVersion(orderDto.getMetadata().getEntityVersion() + 123)
        .quantity(BigDecimal.ONE)
        .build();

    try
    {
      client.dispatch(addItemCommand).get();
      fail("Should have failed");
    } catch (ExecutionException exception)
    {
      assertTrue(exception.getCause() instanceof IdempotencyException);
    }
  }

  private OrderDto addItem(OrderDto orderDto, String itemId, BigDecimal quantity, String skuId, EntryMethodDto entryMethod) throws Exception
  {
    var addItemCommand = AddItemToOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .itemId(itemId)
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .quantity(quantity)
        .skuId(skuId)
        .entryMethod(entryMethod)
        .inputAttributes(new HashMap<>())
        .build();

    var addResponse = (AddItemToOrderCommandResponse) client.dispatch(addItemCommand).get();

    assertNotNull(addResponse);
    var responseDto = addResponse.getOrderDto();
    assertNotNull(responseDto);

    assertEquals(orderDto.getItems().size() + 1, responseDto.getItems().size());

    var lastOrderItem = responseDto.getItems().get(responseDto.getItems().size() - 1);

    assertNotNull(lastOrderItem);
    assertEquals(itemId, lastOrderItem.getItem().getItemId());
    assertEquals(quantity, lastOrderItem.getQuantity());

    return responseDto;
  }

  private OrderDto addItemWithLinkedItems(OrderDto orderDto, String itemId, BigDecimal quantity, String skuId, EntryMethodDto entryMethod,
                                          List<String> linkedItems) throws Exception
  {
    var addItemCommand = AddItemToOrderCommand.builder()
            .orderId(orderDto.getOrderId())
            .itemId(itemId)
            .entityVersion(orderDto.getMetadata().getEntityVersion())
            .quantity(quantity)
            .skuId(skuId)
            .entryMethod(entryMethod)
            .inputAttributes(new HashMap<>())
            .build();

    var addResponse = (AddItemToOrderCommandResponse) client.dispatch(addItemCommand).get();

    assertNotNull(addResponse);
    var responseDto = addResponse.getOrderDto();
    assertNotNull(responseDto);

    assertEquals(orderDto.getItems().size() + linkedItems.size() + 1, responseDto.getItems().size());

    var lastOrderItem = responseDto.getItems().get(responseDto.getItems().size() - 1);

    assertNotNull(lastOrderItem);
    assertEquals(quantity, lastOrderItem.getQuantity());

    return responseDto;
  }

  private OrderDto voidItem(OrderDto orderDto, String itemId) throws Exception
  {
    var voidItemCommand = VoidItemOnOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .orderItemId(itemId)
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .build();

    var voidResponse = (VoidItemOnOrderCommandResponse) client.dispatch(voidItemCommand).get();

    assertNotNull(voidResponse);
    var responseDto = voidResponse.getOrderDto();
    assertNotNull(responseDto);

    var lastOrderItem = responseDto.getItems().get(responseDto.getItems().size() - 1);

    assertNotNull(lastOrderItem);
    assertTrue(lastOrderItem.getVoided());

    return responseDto;
  }

  private OrderDto voidPayment(OrderDto orderDto, String orderPaymentId) throws Exception
  {
    var voidPaymentCommand = VoidPaymentOnOrderCommand.builder()
            .orderId(orderDto.getOrderId())
            .orderPaymentId(orderPaymentId)
            .entityVersion(orderDto.getMetadata().getEntityVersion())
            .build();

    var voidResponse = (VoidPaymentOnOrderCommandResponse) client.dispatch(voidPaymentCommand).get();

    assertNotNull(voidResponse);
    var responseDto = voidResponse.getOrderDto();
    assertNotNull(responseDto);

    var lastOrderPayment = responseDto.getPayments().get(responseDto.getPayments().size() - 1);

    assertNotNull(lastOrderPayment);
    assertTrue(lastOrderPayment.getVoided());

    return responseDto;
  }


  private OrderDto changeItemQuantity(OrderDto orderDto, String itemId, BigDecimal quantity) throws Exception
  {
    var changeItemQuantityCommand = ChangeItemQuantityCommand.builder()
            .orderId(orderDto.getOrderId())
            .orderItemId(itemId)
            .entityVersion(orderDto.getMetadata().getEntityVersion())
            .quantity(quantity)
            .build();

    var changeResponse = (ChangeItemQuantityCommandResponse) client.dispatch(changeItemQuantityCommand).get();

    assertNotNull(changeResponse);
    var responseDto = changeResponse.getOrderDto();
    assertNotNull(responseDto);

    var lastOrderItem = responseDto.getItems().get(responseDto.getItems().size() - 1);

    assertNotNull(lastOrderItem);
    assertEquals(itemId, lastOrderItem.getOrderItemId());
    assertEquals(quantity, lastOrderItem.getQuantity());

    return responseDto;
  }

  private OrderDto changeItemQuantityWithLinkedItems(OrderDto orderDto, String itemId, BigDecimal quantity) throws Exception
  {
    var changeItemQuantityCommand = ChangeItemQuantityCommand.builder()
            .orderId(orderDto.getOrderId())
            .orderItemId(itemId)
            .entityVersion(orderDto.getMetadata().getEntityVersion())
            .quantity(quantity)
            .build();

    var changeResponse = (ChangeItemQuantityCommandResponse) client.dispatch(changeItemQuantityCommand).get();

    assertNotNull(changeResponse);
    var responseDto = changeResponse.getOrderDto();
    assertNotNull(responseDto);

    return responseDto;
  }

  private OrderDto addPayment(OrderDto orderDto, String tenderId, BigDecimal authorizedAmount) throws Exception
  {
    var addPaymentCommand = AddPaymentToOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .tenderId(tenderId)
        .authorizedAmount(CurrencyAmountDto.builder()
            .currencyCode("EUR")
            .amount(authorizedAmount)
            .build())
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .build();

    var addResponse = (AddPaymentToOrderCommandResponse) client.dispatch(addPaymentCommand).get();

    assertNotNull(addResponse);
    var responseDto = addResponse.getOrderDto();

    assertEquals(orderDto.getPayments().size() + 1, responseDto.getPayments().size());

    var lastOrderPayment = responseDto.getPayments().get(responseDto.getPayments().size() - 1);

    assertNotNull(lastOrderPayment);
    assertEquals(tenderId, lastOrderPayment.getTender().getTenderId());
    assertEquals(authorizedAmount, lastOrderPayment.getAuthorizedAmount().getAmount());

    return responseDto;
  }

  private OrderDto getOrder(String orderId) throws Exception
  {
    var getOrderQuery = GetOrderQuery.builder()
        .orderId(orderId)
        .build();

    var getOrderResponse = (GetOrderQueryResponse) client.dispatch(getOrderQuery).get();
    assertNotNull(getOrderResponse);

    return getOrderResponse.getOrderDto();
  }

  private void getOrderThatDoesNotExist() throws Exception
  {
    var getOrderQuery = GetOrderQuery.builder()
        .orderId("does-not-exist")
        .build();

    var getOrderResponse = (GetOrderQueryResponse) client.dispatch(getOrderQuery).get();
    assertNull(getOrderResponse.getOrderDto());
  }

  private OrderDto acceptOrder(OrderDto orderDto) throws Exception
  {
    var acceptOrderCommand = AcceptOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .build();

    var acceptOrderCommandResponse = (AcceptOrderCommandResponse) client.dispatch(acceptOrderCommand).get();
    assertNotNull(acceptOrderCommandResponse);

    return acceptOrderCommandResponse.getOrderDto();

  }

  private OrderDto cancelOrder(OrderDto orderDto) throws Exception
  {
    var cancelledOrderCommand = CancelOrderCommand.builder()
            .orderId(orderDto.getOrderId())
            .entityVersion(orderDto.getMetadata().getEntityVersion())
            .build();

    var cancelledOrderCommandResponse = (CancelOrderCommandResponse) client.dispatch(cancelledOrderCommand).get();
    assertThat(cancelledOrderCommandResponse).isNotNull();

    return cancelledOrderCommandResponse.getOrderDto();
  }

  @Test
  public void orderWithNegativePriceItem() throws Exception
  {
    var itemId = "200";
    addCatalogItem(itemId, true, new BigDecimal("2.00"));

    var newOrder = createNewOrder();
    var quantity = BigDecimal.ONE;
    var order = addItem(newOrder, itemId, quantity, "", EntryMethodDto.MANUAL);

    assertThat(order.getTotals().getAmount()).isEqualTo(new BigDecimal("2.00").negate());
    assertThat(order.getItems().get(0).getUnitPrice()).isEqualTo(new BigDecimal("2.00").negate());

    var tenderId = "EUR";
    var authorizedAmount = BigDecimal.TEN;

    var exception = assertThrows(ExecutionException.class, () -> addPayment(order, tenderId, authorizedAmount));
    assertThat(exception.getLocalizedMessage()).isEqualTo("com.tgcs.ecp.framework.common.exception.EcpException: Impossible to pay order, the total is negative.");

    var itemId2 = "300";
    addCatalogItem(itemId2, false, new BigDecimal("3.00"));

    var orderWithItems = addItem(order, itemId2, quantity, "", EntryMethodDto.MANUAL);
    assertThat(orderWithItems.getTotals().getAmount()).isEqualTo(new BigDecimal("1.00"));

    var orderWithPayment = addPayment(orderWithItems, tenderId, authorizedAmount);
    assertThat(orderWithPayment).isNotNull();

    addCatalogItem(itemId, false, new BigDecimal("2.00"));
    var orderWithThreeItems = addItem(orderWithPayment, itemId, quantity, "", EntryMethodDto.MANUAL);

    assertThat(orderWithThreeItems).isNotNull();
    assertThat(orderWithThreeItems.getItems().get(2).getUnitPrice()).isEqualTo(new BigDecimal("2.00"));
    assertThat(orderWithThreeItems.getTotals().getAmount()).isEqualTo(new BigDecimal("3.00"));

    var acceptedOrder = acceptOrder(orderWithThreeItems);
    assertThat(acceptedOrder).isNotNull();
    assertThat(acceptedOrder.getItems().size()).isEqualTo(3);
  }
}
