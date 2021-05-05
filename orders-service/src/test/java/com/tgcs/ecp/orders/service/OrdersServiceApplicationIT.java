package com.tgcs.ecp.orders.service;

import com.tgcs.ecp.orders.api.command.AddItemToOrderCommand;
import com.tgcs.ecp.orders.api.command.AddItemToOrderCommandResponse;
import com.tgcs.ecp.orders.api.command.CreateOrderCommand;
import com.tgcs.ecp.orders.api.command.CreateOrderCommandResponse;
import com.tgcs.ecp.orders.client.OrdersClient;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import org.junit.Rule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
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
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testcontainers.containers.Network.newNetwork;

@Testcontainers
@ExtendWith(SpringExtension.class)
@EnableAutoConfiguration
@SpringBootTest
public class OrdersServiceApplicationIT
{
  private static final String mongoContainer = "mongodb";
  @Rule
  public static Network network = newNetwork();
  @Container()
  public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4-bionic").withNetwork(network).withNetworkAliases(mongoContainer);

  @Rule
  public static final GenericContainer appContainer = new GenericContainer("orders:latest").withNetwork(network);

  @Autowired
  @Qualifier("ecpOrdersClient")
  OrdersClient client;

  @Autowired
  OrderItemFactory factory;
  //region test data
  String itemId = "123";
  String skuId = "456";

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry)
  {
    mongo.start();
    mongo.waitingFor(Wait.forListeningPort());

    appContainer.addEnv("spring.data.mongodb.host", mongoContainer);
    appContainer.start();
    appContainer.waitingFor(Wait.forListeningPort());
    registry.add("ecp.orders.client.port", appContainer.getMappedPort(8080)::intValue);
  }
  //endregion

  @Test
  public void createOrderIT() throws ExecutionException, InterruptedException
  {
    CreateOrderCommand createCommand = new CreateOrderCommand.CreateOrderCommandBuilder().build();

    var createResponse = (CreateOrderCommandResponse) client.dispatch(createCommand).get();

    assertNotNull(createResponse);
    var orderDto = createResponse.getOrderDto();
    assertNotNull(orderDto);

    assertNotNull(orderDto.getMetadata());

    AddItemToOrderCommand addItemCommand = new AddItemToOrderCommand.AddItemToOrderCommandBuilder()
        .orderId(orderDto.getOrderId())
        .itemId(itemId)
        .skuId(skuId)
        .entityVersion(orderDto.getMetadata().getEntityVersion())
        .quantity(BigDecimal.ONE)
        .build();

    var addResponse = (AddItemToOrderCommandResponse) client.dispatch(addItemCommand).get();

    assertNotNull(addResponse);
    assertNotNull(addResponse.getOrderDto().getItems().get(0));

    var test = addResponse.getOrderDto().getItems().get(0);

    assertEquals("123", test.getItem().getItemId());
    assertEquals(BigDecimal.ONE, test.getQuantity());

  }

}
