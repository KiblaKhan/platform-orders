package com.tgcs.ecp.orders.domain.config;

import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.service.OrdersDomainServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersDomainAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersDomainAutoConfig.class);

  @Bean
  public OrdersDomainService ordersDomainService()
  {
    logger.debug("Create OrdersDomainService");
    return new OrdersDomainServiceImpl();
  }
}
