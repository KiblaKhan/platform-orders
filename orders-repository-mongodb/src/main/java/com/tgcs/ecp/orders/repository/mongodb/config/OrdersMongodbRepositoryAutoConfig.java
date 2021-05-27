package com.tgcs.ecp.orders.repository.mongodb.config;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.repository.mongodb.OrdersRepositoryImpl;
import com.tgcs.ecp.orders.repository.mongodb.SpringDataOrdersRepository;
import com.tgcs.ecp.spring.mongodb.MongoStringIdGeneratorImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Date;

@EnableMongoAuditing()
@EnableMongoRepositories("com.tgcs.ecp.orders.repository.mongodb")
@Configuration
public class OrdersMongodbRepositoryAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersMongodbRepositoryAutoConfig.class);

  @Bean
  StringIdGenerator stringIdGenerator()
  {
    return new MongoStringIdGeneratorImpl();
  }

  @Bean
  OrdersRepository ordersRepository(SpringDataOrdersRepository repository, OrderMapper mapper)
  {
    logger.debug("Creating Mongodb OrdersRepository");
    return new OrdersRepositoryImpl(repository, mapper);
  }
}
