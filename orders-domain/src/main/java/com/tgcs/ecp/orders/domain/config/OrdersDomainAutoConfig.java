package com.tgcs.ecp.orders.domain.config;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.factory.OrderFactory;
import com.tgcs.ecp.orders.domain.factory.OrderFactoryImpl;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactoryImpl;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactory;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactoryImpl;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import com.tgcs.ecp.orders.domain.validation.OrderValidationServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersDomainAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersDomainAutoConfig.class);

  @Bean
  OrderItemFactory orderItemFactory(StringIdGenerator stringIdGenerator)
  {
    logger.debug("Create OrderItemFactory");
    return new OrderItemFactoryImpl(stringIdGenerator);
  }

  @Bean
  OrderFactory ordersFactory(StringIdGenerator stringIdGenerator)
  {
    logger.debug("Create OrdersFactory");
    return new OrderFactoryImpl(stringIdGenerator);
  }

  @Bean
  OrderPaymentFactory orderPaymentFactory(StringIdGenerator stringIdGenerator, TenderService tenderService)
  {
    logger.debug("Create OrderPaymentFactory");
    return new OrderPaymentFactoryImpl(stringIdGenerator, tenderService);
  }

  @Bean
  OrderValidationService orderValidationService()
  {
    logger.debug("Create Order Validation Service");
    return new OrderValidationServiceImpl();
  }
}
