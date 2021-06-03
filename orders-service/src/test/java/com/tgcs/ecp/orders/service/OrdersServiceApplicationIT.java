package com.tgcs.ecp.orders.service;

import com.tgcs.ecp.orders.api.client.http.config.OrdersClientGeneratedAutoConfig;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddPaymentToOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.api.command.CreateOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.SubmitOrderCommand;
import com.tgcs.ecp.orders.api.command.SubmitOrderCommandResponse;
import com.tgcs.ecp.orders.api.query.GetOrderQuery;
import com.tgcs.ecp.orders.api.query.GetOrderQueryResponse;
import com.tgcs.ecp.orders.client.OrdersClient;
import com.tgcs.ecp.orders.model.CurrencyAmountDto;
import com.tgcs.ecp.orders.model.OrderDto;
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

import static com.tgcs.ecp.testing.EcpDockerImage.MONGO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.testcontainers.containers.Network.newNetwork;

@Testcontainers
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {OrdersClientGeneratedAutoConfig.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class OrdersServiceApplicationIT
{
  private static final String mongoContainer = "mongodb";

  @Rule
  public static Network network = newNetwork();

  @Container()
  public static final MongoDBContainer mongo = new MongoDBContainer(MONGO.getDockerImageName())
      .withNetwork(network)
      .withNetworkAliases(mongoContainer);

  @Rule
  public static final GenericContainer appContainer = new GenericContainer("orders:latest")
      .withEnv("JAVA_OPTIONS", "-Dspring.profiles.active=noAuthentication")
      .withNetwork(network);

  @Autowired
  private OrdersClient client;

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry)
  {
    mongo.waitingFor(Wait.forListeningPort());
    mongo.start();

    appContainer.addEnv("spring.data.mongodb.host", mongoContainer);
    appContainer.waitingFor(Wait.forHealthcheck());
    appContainer.start();
    registry.add("ecp.orders.client.port", appContainer.getMappedPort(8080)::intValue);
  }

  @Test
  public void basicOrderInteractionIT() throws Exception
  {
    var newOrder = createNewOrder();

    var itemId = "111";
    var quantity = new BigDecimal(2);

    var orderWithItem = addItem(newOrder, itemId, quantity);

    var retrievedOrder = getOrder(orderWithItem.getOrderId());

    var tenderId = "EUR";
    var authorizedAmount = BigDecimal.TEN;

    var orderWithPayment = addPayment(retrievedOrder, tenderId, authorizedAmount);

    assertNotNull(orderWithPayment);

    var orderSubmitted = submitOrder(orderWithPayment);

    assertNotNull(orderSubmitted);
  }

  @Test
  public void orderInteractionFailuresIT() throws Exception
  {
    getOrderThatDoesNotExist();

    var newOrder = createNewOrder();

    addItemIdempotencyFailure(newOrder);

    var submittedOrder = submitOrder(newOrder);
    orderDoubleSubmitFailure(submittedOrder);
  }

  private OrderDto createNewOrder() throws Exception
  {
    var createCommand = CreateOrderCommand.builder().build();

    var createResponse = (CreateOrderCommandResponse) client.dispatch(createCommand).get();

    assertNotNull(createResponse);
    var orderDto = createResponse.getOrderDto();
    assertNotNull(orderDto);
    assertNotNull(orderDto.getMetadata());

    return orderDto;
  }

  @Test
  private void orderDoubleSubmitFailure(OrderDto orderDto) throws Exception
  {
    var submitOrderCommand = SubmitOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .build();

    try
    {
      var submitOrderCommandResponse = (SubmitOrderCommandResponse) client.dispatch(submitOrderCommand).get();
      fail("Should have failed");
    } catch (Exception exception)
    {
      assertTrue(exception.getMessage().contains("400"));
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
      var addResponse = (AddItemToOrderCommandResponse) client.dispatch(addItemCommand).get();
      fail("Should have failed");
    } catch (Exception exception)
    {
      // TODO: this should actually return a 409 (Conflict), will be addressed in story B-62882.
      assertTrue(exception.getMessage().contains("404"));
    }
  }

  private OrderDto addItem(OrderDto orderDto, String itemId, BigDecimal quantity) throws Exception
  {
    var addItemCommand = AddItemToOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .itemId(itemId)
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .quantity(quantity)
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

    try
    {
      var getOrderResponse = (GetOrderQueryResponse) client.dispatch(getOrderQuery).get();
      fail("Should have failed");
    } catch (Exception exception)
    {
      assertTrue(exception.getMessage().contains("404"));
    }

  }

  private OrderDto submitOrder(OrderDto orderDto) throws Exception
  {
    var submitOrderCommand = SubmitOrderCommand.builder()
        .orderId(orderDto.getOrderId())
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .build();

    var submitOrderCommandResponse = (SubmitOrderCommandResponse) client.dispatch(submitOrderCommand).get();
    assertNotNull(submitOrderCommandResponse);

    return submitOrderCommandResponse.getOrderDto();

  }

}
