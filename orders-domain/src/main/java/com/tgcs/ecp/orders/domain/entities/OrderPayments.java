package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.domain.exception.UnknownOrderPaymentException;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.text.OrdersText;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class OrderPayments
{
  private List<OrderPayment> paymentList;
  private Currency currency;

  public OrderPayments(Currency currency)
  {
    this.currency = currency;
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
    return getActivePayments().size();
  }

  public Optional<OrderPayment> getPaymentById(OrderPaymentId orderPaymentId)
  {
    return paymentList.stream()
            .filter(p -> p.getId().equals(Objects.requireNonNull(orderPaymentId)))
            .findAny();
  }

  public boolean isEqualOrOverAmount(BigDecimal amount)
  {
    if (paymentList.isEmpty() && BigDecimal.ZERO.compareTo(amount) > 0)
    {
      return false;
    }
    else
    {
      CurrencyAmount amountPaid = this.getPaidAmount();

      return amountPaid.getAmount().compareTo(amount) >= 0;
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
    return getActivePayments().stream()
            .map(OrderPayment::getAuthorizedAmount)
            .reduce(new CurrencyAmount(currency, BigDecimal.ZERO), CurrencyAmount::add);
  }

  public void voidOrderPayment(OrderPaymentId orderPaymentId)
  {
    Objects.requireNonNull(orderPaymentId);

    getPaymentById(orderPaymentId)
            .ifPresentOrElse(OrderPayment::voidPayment, () -> {
              throw new NotFoundException(OrdersText.orderPaymentNotPresent());
            });
  }

}
