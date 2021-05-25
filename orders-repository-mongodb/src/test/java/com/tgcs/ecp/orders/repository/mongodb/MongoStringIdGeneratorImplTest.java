package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.spring.mongodb.MongoStringIdGeneratorImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MongoStringIdGeneratorImplTest
{
  @Test
  public void generateIdTest()
  {
    var generator = new MongoStringIdGeneratorImpl();

    var id1 = generator.generateId();
    var id2 = generator.generateId();

    assertNotNull(id1);
    assertNotEquals(id1, id2);
  }
}
