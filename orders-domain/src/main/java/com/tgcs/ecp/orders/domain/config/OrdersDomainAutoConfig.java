package com.tgcs.ecp.orders.domain.config;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.factory.OrderFactory;
import com.tgcs.ecp.orders.domain.factory.OrderFactoryImpl;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactoryImpl;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactory;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactoryImpl;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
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

  @Bean
  OrderItemFactory orderItemFactory(StringIdGenerator stringIdGenerator, ItemService itemService, PriceService priceService)
  {
    logger.debug("Create OrderItemFactory");
    return new OrderItemFactoryImpl(stringIdGenerator, itemService, priceService);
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
}
