package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.orders.domain.exception.UnknownOrderPaymentException;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class OrderPaymentsTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @Test
  public void isOverAmountTest()
  {
    var amount = BigDecimal.valueOf(66);
    var paymentId = "123";
    var authAmount = new CurrencyAmount(currencyEUR, amount);

    var payments = new OrderPayments(currencyEUR);
    var paymentEmpty = new OrderPayments(currencyEUR);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(authAmount)
            .build();

    payments.addPayment(payment);

    assertTrue(payments.isEqualOrOverAmount(BigDecimal.ONE));
    assertFalse(payments.isEqualOrOverAmount(BigDecimal.valueOf(100)));
    assertFalse(paymentEmpty.isEqualOrOverAmount(BigDecimal.ONE));
    assertFalse(paymentEmpty.isEqualOrOverAmount(BigDecimal.valueOf(-10)));
  }

  @Test
  public void addPaymentTest()
  {
    var paymentId = "123";
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(currencyEUR, amount);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(authAmount)
            .build();

    var payments = new OrderPayments(currencyEUR);

    payments.addPayment(payment);

    assertNotNull(payments);

  }

  @Test
  public void addNullPaymentExceptionTest()
  {
    OrderPayment payment = null;

    var payments = new OrderPayments(currencyEUR);

    assertThrows(NullPointerException.class, () -> payments.addPayment(payment));

  }

  @Test
  public void containsPaymentTest()
  {
    var paymentId = "123";
    var fakePaymentId = "456";
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(currencyEUR, amount);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(authAmount)
            .build();

    var payments = new OrderPayments(currencyEUR);

    payments.addPayment(payment);

    assertTrue(payments.containsPayment(new OrderPaymentId(paymentId)));

    assertFalse(payments.containsPayment(new OrderPaymentId(fakePaymentId)));
  }

  @Test
  public void getPaymentsListTest()
  {
    var paymentId = "123";
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(currencyEUR, amount);

    var payments = new OrderPayments(currencyEUR);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(authAmount)
            .build();

    payments.addPayment(payment);

    var testList = payments.getPayments();

    assertTrue(testList.getClass().getSimpleName().equals("UnmodifiableRandomAccessList"));
  }

  @Test
  public void getPaidAmountAndActiveCountTest()
  {
    var paymentId = "123";
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(currencyEUR, amount);

    var secondPaymentId = "456";
    var secondAmount = BigDecimal.valueOf(34);
    var secondAuthAmount = new CurrencyAmount(currencyEUR, secondAmount);

    var thirdPaymentId = "789";
    var thirdAmount = BigDecimal.TEN;
    var thidAuthAmount = new CurrencyAmount(currencyEUR, thirdAmount);

    var payments = new OrderPayments(currencyEUR);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(authAmount)
            .build();

    payments.addPayment(payment);

    var payment2 = OrderPayment.newBuilder()
            .orderPaymentId(secondPaymentId)
            .authorizedAmount(secondAuthAmount)
            .build();

    payments.addPayment(payment2);

    var payment3 = OrderPayment.newBuilder()
            .orderPaymentId(thirdPaymentId)
            .authorizedAmount(thidAuthAmount)
            .voided(true)
            .build();

    payments.addPayment(payment3);

    assertEquals(BigDecimal.valueOf(100), payments.getPaidAmount().getAmount());
    assertEquals(3, payments.getPaymentsCount());
    assertEquals(2, payments.getActivePaymentsCount());
    assertTrue(payments.getActivePayments().contains(payment));
    assertEquals(Optional.empty(), payments.getPaymentById(new OrderPaymentId("987654321")));
  }

  @Test
  public void voidNullPaymentExceptionTest()
  {
    var payments = new OrderPayments(currencyEUR);

    assertThrows(NullPointerException.class, () -> payments.voidOrderPayment(null));
  }

  @Test
  public void voidPaymentNotPresentExceptionTest()
  {
    var payments = new OrderPayments(currencyEUR);

    assertThrows(NotFoundException.class, () -> payments.voidOrderPayment(new OrderPaymentId("123")));
  }
}
