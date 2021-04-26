package com.tgcs.ecp.orders.repository.mongodb.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@EnableMongoAuditing()
@EnableMongoRepositories("com.tgcs.ecp.orders.repository.mongodb")
@Configuration
public class OrdersMongodbRepositoryAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersMongodbRepositoryAutoConfig.class);

}
