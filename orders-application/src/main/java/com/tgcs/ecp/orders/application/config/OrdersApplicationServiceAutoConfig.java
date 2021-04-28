package com.tgcs.ecp.orders.application.config;

import com.tgcs.ecp.orders.api.handler.OrdersCommandDispatcher;
import com.tgcs.ecp.orders.api.handler.OrdersCommandHandler;
import com.tgcs.ecp.orders.api.handler.OrdersQueryDispatcher;
import com.tgcs.ecp.orders.api.handler.OrdersQueryHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;

@Configuration
public class OrdersApplicationServiceAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersApplicationServiceAutoConfig.class);

}