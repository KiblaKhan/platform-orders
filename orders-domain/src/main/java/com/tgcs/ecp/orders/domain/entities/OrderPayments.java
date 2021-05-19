package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class OrderPayments
{
  private List<OrderPayment> paymentList;

  public OrderPayments()
  {
    this.paymentList = new ArrayList<>();
  }

  public List<OrderPayment> getPayments()
  {
    return Collections.unmodifiableList(paymentList);
  }

  public List<OrderPayment> getActivePayments()
  {
    return Collections.unmodifiableList(
            paymentList.stream()
                    .filter(p -> !p.isVoided())
                    .collect(Collectors.toList()));
  }


  public int getPaymentsCount()
  {
    return paymentList.size();
  }

  public int getActivePaymentsCount()
  {
    return paymentList.stream()
            .filter(p -> !p.isVoided())
            .collect(Collectors.toList())
            .size();
  }

  public OrderPayment getPaymentById(OrderPaymentId orderPaymentId)
  {
    return paymentList.stream()
            .filter(p -> p.getId().equals(orderPaymentId))
            .findAny()
            .orElse(null);
  }

  public boolean isEqualOrOverAmount(BigDecimal amount)
  {
    if (paymentList.isEmpty() && BigDecimal.ZERO.compareTo(amount) > 0)
    {
      return false;
    }
    else
    {
      BigDecimal amountPaid = this.getPaidAmount().getAmount();

      return amountPaid.compareTo(amount) >= 0;
    }
  }

  public void addPayment(OrderPayment payment)
  {
    paymentList.add(Objects.requireNonNull(payment));
  }

  public boolean containsPayment(OrderPaymentId orderPaymentId)
  {
    return paymentList.stream()
            .anyMatch(x -> x.getId().equals(Objects.requireNonNull(orderPaymentId)));
  }


  public CurrencyAmount getPaidAmount()
  {
    return new CurrencyAmount(Currency.getInstance("EUR"),
            getActivePayments().stream()
                    .map(OrderPayment::getAuthorizedAmount)
                    .map(CurrencyAmount::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
  }

}
