package com.tgcs.ecp.orders.api.client.http.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(OrdersClientProperties.class)
public class OrdersClientAutoConfig
{

}
