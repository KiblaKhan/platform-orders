package com.tgcs.ecp.orders.repository.mongodb;

import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import org.bson.types.ObjectId;

public class MongoStringIdGeneratorImpl implements StringIdGenerator
{
  @Override
  public String generateId()
  {
    return new ObjectId().toString();
  }
}
