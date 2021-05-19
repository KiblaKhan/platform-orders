package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class OrderPaymentsTest
{
  @Test
  public void isOverAmountTest()
  {
    var amount = BigDecimal.valueOf(66);
    var paymentId = "123";
    var authAmount = new CurrencyAmount(Currency.getInstance("EUR"), amount);

    var payments = new OrderPayments();
    var paymentEmpty = new OrderPayments();

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId(paymentId))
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
    var authAmount = new CurrencyAmount(Currency.getInstance("EUR"), amount);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId(paymentId))
            .authorizedAmount(authAmount)
            .build();

    var payments = new OrderPayments();

    payments.addPayment(payment);

    assertNotNull(payments);

  }

  @Test
  public void addNullPaymentExceptionTest()
  {
    OrderPayment payment = null;

    var payments = new OrderPayments();

    assertThrows(NullPointerException.class, () -> payments.addPayment(payment));

  }

  @Test
  public void containsPaymentTest()
  {
    var paymentId = new OrderPaymentId("123");
    var fakePaymentId = new OrderPaymentId("456");
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(Currency.getInstance("EUR"), amount);

    var payment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(authAmount)
            .build();

    var payments = new OrderPayments();

    payments.addPayment(payment);

    assertTrue(payments.containsPayment(paymentId));

    assertFalse(payments.containsPayment(fakePaymentId));
  }

  @Test
  public void getPaymentsListTest()
  {
    var paymentId = new OrderPaymentId("123");
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(Currency.getInstance("EUR"), amount);

    var payments = new OrderPayments();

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
    var paymentId = new OrderPaymentId("123");
    var amount = BigDecimal.valueOf(66);
    var authAmount = new CurrencyAmount(Currency.getInstance("EUR"), amount);

    var secondPaymentId = new OrderPaymentId("456");
    var secondAmount = BigDecimal.valueOf(34);
    var secondAuthAmount = new CurrencyAmount(Currency.getInstance("EUR"), secondAmount);

    var thirdPaymentId = new OrderPaymentId("789");
    var thirdAmount = BigDecimal.TEN;
    var thidAuthAmount = new CurrencyAmount(Currency.getInstance("EUR"), thirdAmount);

    var payments = new OrderPayments();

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
    assertNull(payments.getPaymentById(new OrderPaymentId("987654321")));

  }

}
