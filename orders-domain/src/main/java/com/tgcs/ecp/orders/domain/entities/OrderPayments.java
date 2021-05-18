package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

public class OrderPayments extends ArrayList<OrderPayment>
{

  private static final long serialVersionUID = -2338626292552177485L;

  public boolean isOverAmount(BigDecimal amount)
  {
    if (this.isEmpty() && BigDecimal.ZERO.compareTo(amount) > 0)
    {
      return false;
    }
    else
    {
      BigDecimal amountPaid = this.stream()
              .filter(p -> !p.isVoided())
              .map(OrderPayment::getAuthorizedAmount)
              .map(CurrencyAmount::getAmount)
              .reduce(BigDecimal.ZERO, BigDecimal::add);

      return amountPaid.compareTo(amount) >= 0;
    }
  }

  public void addPayment(OrderPayment payment)
  {
    this.add(Objects.requireNonNull(payment));
  }

  public boolean containsPayment(OrderPaymentId orderPaymentId)
  {
    return this.stream()
            .anyMatch(x -> x.getId().equals(Objects.requireNonNull(orderPaymentId)));
  }


  public BigDecimal getPaidAmount()
  {
    return this.stream()
            .filter(p -> !p.isVoided())
            .map(OrderPayment::getAuthorizedAmount)
            .map(CurrencyAmount::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

  }

}
