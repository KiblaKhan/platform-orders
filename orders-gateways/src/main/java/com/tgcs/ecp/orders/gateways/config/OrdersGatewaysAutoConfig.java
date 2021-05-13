package com.tgcs.ecp.orders.gateways.config;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.gateways.service.DummyItemServiceImpl;
import com.tgcs.ecp.orders.gateways.service.DummyPriceServiceImpl;
import com.tgcs.ecp.orders.gateways.service.DummyTenderServiceImpl;
import com.tgcs.ecp.orders.repository.TenderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersGatewaysAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(com.tgcs.ecp.orders.gateways.config.OrdersGatewaysAutoConfig.class);

  @Bean
  public ItemService itemService()
  {
    logger.debug("Create DummyItemServiceImpl");
    return new DummyItemServiceImpl();
  }

  @Bean
  public PriceService priceService()
  {
    logger.debug("Create DummyPriceServiceImpl");
    return new DummyPriceServiceImpl();
  }

  @Bean
  public TenderService tenderService(TenderRepository tenderRepository)
  {
    logger.debug("Create DummyTenderServiceImpl");
    return new DummyTenderServiceImpl(tenderRepository);
  }

}
