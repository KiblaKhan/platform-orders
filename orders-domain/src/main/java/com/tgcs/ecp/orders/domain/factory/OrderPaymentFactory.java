package com.tgcs.ecp.orders.domain.factory;

import com.tgcs.ecp.orders.domain.entities.OrderPayment;

import java.math.BigDecimal;

public interface OrderPaymentFactory
{
  OrderPayment create(String tenderId, BigDecimal authorizedAmount);
}
