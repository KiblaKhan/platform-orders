package com.tgcs.ecp.orders.application.config;

import com.tgcs.ecp.framework.mapper.mappers.CommonMapperMapStruct;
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
  OrderMapper orderMapper(CommonMapperMapStruct commonMapper)
  {
    logger.debug("Create Order Mapper");
    return new OrderMapperMapstructImpl(commonMapper);
  }
}