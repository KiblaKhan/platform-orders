package com.tgcs.ecp.orders.application.config;

import com.tgcs.ecp.orders.api.handler.AcceptOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.AddItemToOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.AddPaymentToOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.CancelOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.ChangeItemQuantityCommandHandler;
import com.tgcs.ecp.orders.api.handler.CreateOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.GetOrderQueryHandler;
import com.tgcs.ecp.orders.api.handler.OrdersCommandDispatcher;
import com.tgcs.ecp.orders.api.handler.OrdersQueryDispatcher;
import com.tgcs.ecp.orders.api.handler.VoidItemOnOrderCommandHandler;
import com.tgcs.ecp.orders.api.handler.VoidPaymentOnOrderCommandHandler;
import com.tgcs.ecp.orders.application.handler.AcceptOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.AddItemToOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.AddPaymentToOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.CancelOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.ChangeItemQuantityCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.CreateOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.GetOrderQueryHandlerImpl;
import com.tgcs.ecp.orders.application.handler.VoidItemOnOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.application.handler.VoidPaymentOnOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.factory.OrderFactory;
import com.tgcs.ecp.orders.domain.factory.OrderItemFactory;
import com.tgcs.ecp.orders.domain.factory.OrderPaymentFactory;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstruct;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdersApplicationServiceAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersApplicationServiceAutoConfig.class);

  @Bean
  CreateOrderCommandHandler createOrderCommandHandler(
      OrdersRepository repository,
      OrdersCommandDispatcher dispatcher,
      OrderMapper mapper,
      OrderFactory orderFactory
  )
  {
    logger.debug("Create CreateOrderCommandHandler");
    var handler = new CreateOrderCommandHandlerImpl(repository, mapper, orderFactory);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  AddItemToOrderCommandHandler addItemToOrderCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper,
          OrderItemFactory orderItemFactory,
          ItemService itemService,
          EntryMethodMapperMapstruct entryMethodMapper,
          OrderValidationService orderValidationService
  )
  {
    logger.debug("Create AddItemToOrderCommandHandler");
    var handler = new AddItemToOrderCommandHandlerImpl(repository, mapper, orderItemFactory, itemService, entryMethodMapper, orderValidationService);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  GetOrderQueryHandler getOrderQueryHandler(
      OrdersRepository repository,
      OrdersQueryDispatcher dispatcher,
      OrderMapper mapper
  )
  {
    logger.debug("Create CreateOrderCommandHandler");
    var handler = new GetOrderQueryHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  AddPaymentToOrderCommandHandler addPaymentToOrderCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper,
          OrderPaymentFactory factory
  )
  {
    logger.debug("Create AddPaymentToOrderCommandHandler");
    var handler = new AddPaymentToOrderCommandHandlerImpl(repository, mapper, factory);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  AcceptOrderCommandHandler acceptOrderCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create AcceptOrderCommandHandler");
    var handler = new AcceptOrderCommandHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  VoidItemOnOrderCommandHandler voidItemOnOrderCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create VoidItemOnOrderCommandHandler");
    var handler = new VoidItemOnOrderCommandHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  ChangeItemQuantityCommandHandler changeItemQuantityCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create ChangeItemQuantityCommandHandler");
    var handler = new ChangeItemQuantityCommandHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  CancelOrderCommandHandler cancelOrderCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create CancelOrderCommandHandler");
    var handler = new CancelOrderCommandHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }

  @Bean
  VoidPaymentOnOrderCommandHandler voidPaymentOnOrderCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create VoidPaymentOnOrderCommandHandler");
    var handler = new VoidPaymentOnOrderCommandHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }

}
