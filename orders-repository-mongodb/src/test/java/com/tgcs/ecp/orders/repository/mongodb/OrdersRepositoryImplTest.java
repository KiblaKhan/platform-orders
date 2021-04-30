package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@ExtendWith(SpringExtension.class)
@EnableAutoConfiguration
@SpringBootTest(classes = {OrdersRepositoryImplTest.class})
public class OrdersRepositoryImplTest
{
  @Container
  public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4-bionic");

  @Autowired
  OrdersRepository repository;

  @DynamicPropertySource
  public static void setProperties(DynamicPropertyRegistry registry)
  {
    mongo.start();
    mongo.waitingFor(Wait.forListeningPort());

    registry.add("spring.data.mongodb.host", mongo::getHost);
    registry.add("spring.data.mongodb.port", mongo.getMappedPort(27017)::intValue);
  }

  @Test
  public void generateIdTest()
  {
    var newId1 = repository.generateId();
    var newId2 = repository.generateId();

    assertNotNull(newId1);
    assertTrue(newId1.hasValue());
    assertNotNull(newId1.getValue());
    assertNotEquals(newId1, newId2);
  }

  @Test
  public void saveTest()
  {
    var orderId = repository.generateId();
    var order = new Order(orderId);
    var result = repository.save(order);

    assertNotNull(result);
    assertEquals(order, result);
  }

  @Test
  public void saveNullTest()
  {
    assertNull(repository.save(null));
  }

  @Test
  public void deleteByIdTest()
  {
    var orderId = repository.generateId();
    var order = new Order(orderId);

    repository.save(order);
    assertTrue(repository.findById(orderId).isPresent());

    repository.deleteById(orderId);
    assertFalse(repository.findById(orderId).isPresent());
  }

  @Test
  public void deleteByIdNullTest()
  {
    assertDoesNotThrow(() -> repository.deleteById(null));
  }

  @Test
  public void findByIdTest()
  {
    var orderId = repository.generateId();
    var order = new Order(orderId);
    var result = repository.save(order);

    assertNotNull(result);
    assertEquals(order, result);
    assertTrue(repository.findById(orderId).isPresent());
  }

  @Test
  public void findByIdNotFoundTest()
  {
    var result = repository.findById(new OrderId("does not exist"));

    assertNotNull(result);
    assertFalse(result.isPresent());
  }

  @Test
  public void findByIdNullTest()
  {
    var result = repository.findById(null);

    assertNotNull(result);
    assertFalse(result.isPresent());
  }

}



