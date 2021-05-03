package com.tgcs.ecp.orders.application.config;

import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.CreateOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.GetOrderQueryHandler;
import com.tgcs.ecp.orders.api.handler.OrdersCommandDispatcher;
import com.tgcs.ecp.orders.api.handler.OrdersCommandHandler;
import com.tgcs.ecp.orders.api.handler.OrdersQueryDispatcher;
import com.tgcs.ecp.orders.api.handler.OrdersQueryHandler;
import com.tgcs.ecp.orders.application.OrdersFactory;
import com.tgcs.ecp.orders.application.handler.AddItemToOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.CreateOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.GetOrderQueryHandlerImpl;
import com.tgcs.ecp.orders.domain.api.OrdersDomainService;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.service.OrderItemFactoryImpl;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersApplicationServiceAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersApplicationServiceAutoConfig.class);

  @Bean
  CreateOrderCommandHandler createOrderCommandHandler(
      OrdersDomainService service,
      OrdersRepository repository,
      @Qualifier("ecpOrdersCommandDispatcher") OrdersCommandDispatcher dispatcher,
      OrderMapper mapper
  )
  {
    logger.debug("Create CreateOrderCommandHandler");
    var handler = new CreateOrderCommandHandlerImpl(service, repository, mapper);
    dispatcher.registerHandler((OrdersCommandHandler) handler);
    return handler;
  }

  @Bean
  AddItemToOrderCommandHandler addItemToOrderCommandHandler(
          OrdersDomainService service,
          OrdersRepository repository,
          @Qualifier("ecpOrdersCommandDispatcher") OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create AddItemToOrderCommandHandler");
    var handler = new AddItemToOrderCommandHandlerImpl(service, repository, mapper);
    dispatcher.registerHandler((OrdersCommandHandler) handler);
    return handler;
  }

  @Bean
  GetOrderQueryHandler getOrderQueryHandler(
      OrdersDomainService service,
      OrdersRepository repository,
      @Qualifier("ecpOrdersQueryDispatcher") OrdersQueryDispatcher dispatcher,
      OrderMapper mapper
  )
  {
    logger.debug("Create CreateOrderCommandHandler");
    var handler = new GetOrderQueryHandlerImpl(service, repository, mapper);
    dispatcher.registerHandler((OrdersQueryHandler) handler);
    return handler;
  }

  @Bean
  OrderItemFactory orderItemFactory()
  {
    logger.debug("Create OrderItemFactory");
    return new OrderItemFactoryImpl();
  }

  @Bean
  OrdersFactory ordersFactory(OrdersRepository repository)
  {
    return new OrdersFactory(repository);
  }
}