package com.tgcs.ecp.orders.gateways.config;

import com.tgcs.ecp.items.api.handler.GetCatalogItemQueryHandler;
import com.tgcs.ecp.items.mapper.CatalogItemMapper;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.gateways.service.DummyTenderServiceImpl;
import com.tgcs.ecp.orders.gateways.service.ItemServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersGatewaysAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(com.tgcs.ecp.orders.gateways.config.OrdersGatewaysAutoConfig.class);

  @Bean
  public ItemService itemService(GetCatalogItemQueryHandler catalogItemQueryHandler, CatalogItemMapper catalogItemMapper)
  {
    logger.debug("Create EcpItemsService");
    return new ItemServiceImpl(catalogItemQueryHandler, catalogItemMapper);
  }

  @Bean
  public TenderService tenderService()
  {
    logger.debug("Create DummyTenderServiceImpl");
    return new DummyTenderServiceImpl();
  }

}
