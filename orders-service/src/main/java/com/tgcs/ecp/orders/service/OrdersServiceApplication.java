package com.tgcs.ecp.orders.service;

import com.tgcs.ecp.orders.service.config.OrdersProperties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(OrdersProperties.class)
@SpringBootApplication
public class OrdersServiceApplication
{

  public static void main(String[] args)
  {
    SpringApplication.run(OrdersServiceApplication.class, args);
  }
}
