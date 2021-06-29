package com.tgcs.ecp.orders.application.config;

import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstruct;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstructImpl;
import com.tgcs.ecp.orders.mapper.mapstruct.OrderMapperMapstructImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersMapperAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersMapperAutoConfig.class);

  @Bean
  OrderMapper orderMapper()
  {
    logger.debug("Create Order Mapper");
    return new OrderMapperMapstructImpl();
  }

  @Bean
  EntryMethodMapperMapstruct entryMethodMapper()
  {
    logger.debug("Create Entry Method Mapper");
    return new EntryMethodMapperMapstructImpl();
  }
}