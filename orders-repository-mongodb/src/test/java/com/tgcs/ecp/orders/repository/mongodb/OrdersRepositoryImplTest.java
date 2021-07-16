package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.domain.common.valueobjects.Metadata;
import com.tgcs.ecp.framework.common.exception.IdempotencyException;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.spring.mongodb.MongoStringIdGeneratorImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;

import java.util.Currency;

import static com.tgcs.ecp.testing.EcpDockerImage.MONGO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@EnableAutoConfiguration
@SpringBootTest(classes = {OrdersRepositoryImplTest.class})
@MockBeans({
    @MockBean(ItemService.class),
    @MockBean(TenderService.class),
    @MockBean(OrderValidationService.class)
})
public class OrdersRepositoryImplTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @Container
  public static final MongoDBContainer mongo = new MongoDBContainer(MONGO.getDockerImageName());

  @Autowired
  OrdersRepository repository;

  @Autowired
  MongoStringIdGeneratorImpl stringIdGenerator;

  @DynamicPropertySource
  public static void setProperties(DynamicPropertyRegistry registry)
  {
    mongo.waitingFor(Wait.forListeningPort());
    mongo.start();

    registry.add("spring.data.mongodb.host", mongo::getHost);
    registry.add("spring.data.mongodb.port", mongo.getMappedPort(27017)::intValue);
  }

  @Test
  public void saveTest()
  {
    var orderId = stringIdGenerator.generateId();
    var order = Order.newBuilder()
            .orderId(orderId)
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .currency(currencyEUR)
            .build();
    var result = repository.save(order);

    assertNotNull(result);
    assertEquals(order, result);
  }

  @Test
  public void saveNullTest()
  {
    assertThrows(NullPointerException.class, () -> repository.save(null));
  }

  @Test
  public void saveIncrementVersionTest()
  {
    var orderId = stringIdGenerator.generateId();
    var order = Order.newBuilder()
            .orderId(orderId)
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .currency(currencyEUR)
            .build();

    var result = repository.save(order);
    assertNotNull(result);
    assertEquals(order, result);
    assertEquals(1, result.getMetadata().getEntityVersion());

    result = repository.save(order);
    assertEquals(2, result.getMetadata().getEntityVersion());
  }

  @Test
  public void saveInvalidEntityVersionTest()
  {
    var orderId = stringIdGenerator.generateId();

    var order = Order.newBuilder()
            .orderId(orderId)
            .metadata(Metadata.newBuilder().entityVersion(1).build())
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .currency(currencyEUR)
            .build();

    var result = repository.save(order);
    assertNotNull(result);
    assertEquals(order, result);
    assertEquals(1, result.getMetadata().getEntityVersion());

    Order finalOrder = Order.newBuilder()
            .orderId(orderId)
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .metadata(Metadata.newBuilder().entityVersion(999).build())
            .currency(currencyEUR)
            .build();

    assertThrows(IdempotencyException.class, () -> repository.save(finalOrder));
  }

  @Test
  public void deleteByIdTest()
  {
    var orderId = stringIdGenerator.generateId();
    var order = Order.newBuilder()
            .orderId(orderId)
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .currency(currencyEUR)
            .build();

    repository.save(order);
    assertTrue(repository.findById(new OrderId(orderId)).isPresent());

    repository.deleteById(new OrderId(orderId));
    assertFalse(repository.findById(new OrderId(orderId)).isPresent());
  }

  @Test
  public void deleteByIdNullTest()
  {
    assertThrows(NullPointerException.class, () -> repository.deleteById(null));
  }

  @Test
  public void findByIdTest()
  {
    var orderId = stringIdGenerator.generateId();
    var order = Order.newBuilder()
            .orderId(orderId)
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .currency(currencyEUR)
            .build();
    var result = repository.save(order);

    assertNotNull(result);
    assertEquals(order, result);
    assertTrue(repository.findById(new OrderId(orderId)).isPresent());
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
    assertThrows(NullPointerException.class, () -> repository.findById(null));
  }

  @Test
  public void findByIdAndEntityVersionTest()
  {
    var orderId = stringIdGenerator.generateId();
    var order = Order.newBuilder()
            .orderId(orderId)
            .totals(OrderTotal.newBuilder().currency(currencyEUR).build())
            .currency(currencyEUR)
            .build();

    var result = repository.save(order);

    assertNotNull(result);
    assertEquals(order, result);
    assertTrue(repository.findById(new OrderId(orderId), 1).isPresent());
    assertThrows(IdempotencyException.class, () -> repository.findById(new OrderId(orderId), 10));
  }

  @Test
  public void findByIdAndEntityVersionNotFoundTest()
  {
    var result = repository.findById(new OrderId("does not exist"), 0);

    assertNotNull(result);
    assertFalse(result.isPresent());
  }

  @Test
  public void findByIdAndEntityVersionNullTest()
  {
    assertThrows(NullPointerException.class, () -> repository.findById(null, 0));
  }
}
