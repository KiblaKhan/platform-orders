package com.tgcs.ecp.orders.application.config;

import com.tgcs.ecp.framework.mapper.mappers.CommonMapper;
import com.tgcs.ecp.orders.mapper.OrderMapper;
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
  CommonMapper commonMapper()
  {
    logger.debug("Create Common Mapper");
    return new CommonMapper();
  }

  @Bean
  OrderMapper orderMapper(CommonMapper commonMapper)
  {
    logger.debug("Create Order Mapper");
    return new OrderMapperMapstructImpl(commonMapper);
  }
}