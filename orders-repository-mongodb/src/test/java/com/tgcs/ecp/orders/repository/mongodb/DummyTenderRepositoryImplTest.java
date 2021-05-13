package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslationText;
import com.tgcs.ecp.orders.repository.TenderRepository;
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

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@EnableAutoConfiguration
@SpringBootTest(classes = {DummyTenderRepositoryImplTest.class})
@MockBeans({
        @MockBean(ItemService.class),
        @MockBean(PriceService.class),
        @MockBean(TenderService.class)
})
public class DummyTenderRepositoryImplTest
{
  @Container
  public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4-bionic");

  @Autowired
  TenderRepository repository;

  @Autowired
  MongoStringIdGeneratorImpl stringIdGenerator;

  @DynamicPropertySource
  public static void setProperties(DynamicPropertyRegistry registry)
  {
    mongo.start();
    mongo.waitingFor(Wait.forListeningPort());

    registry.add("spring.data.mongodb.host", mongo::getHost);
    registry.add("spring.data.mongodb.port", mongo.getMappedPort(27017)::intValue);
  }

  @Test
  public void saveTest()
  {
    var tenderId = new TenderId(stringIdGenerator.generateId());

    var tender = Tender.newBuilder()
            .tenderId(tenderId)
            .currencyCode("EUR")
            .build();

    var result = repository.save(tender);

    assertNotNull(result);
    assertEquals(tender, result);

  }

  @Test
  public void findByIdTest()
  {
    var tenderId = new TenderId(stringIdGenerator.generateId());

    var tender = Tender.newBuilder()
            .tenderId(tenderId)
            .currencyCode("GBP")
            .description(
                    NLSText.newBuilder()
                    .translations(Arrays.asList(new TranslationText("en", "British Sterling")))
                    .build())
            .build();

    var result = repository.save(tender);

    assertNotNull(result);
    assertEquals(tender, result);
    assertTrue(repository.findById(tenderId).isPresent());

  }
}
