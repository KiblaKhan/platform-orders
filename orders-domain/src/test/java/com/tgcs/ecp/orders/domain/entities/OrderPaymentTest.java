package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.text.OrdersText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class OrderPaymentTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");
  
  @Test
  public void orderPaymentTest()
  {
    var paymentId = "123";
    var tenderId = "66";
    var tender = Tender.newBuilder().tenderId(tenderId).build();
    var authorizedAmount = new CurrencyAmount(currencyEUR, BigDecimal.TEN);
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .authorizedAmount(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .build();

    assertNotNull(orderPayment);

    orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
            .voided(true)
            .tender(tender)
            .authorizedAmount(authorizedAmount)
            .attributes(attributes)
            .build();

    assertNotNull(orderPayment);
    assertEquals(tender, orderPayment.getTender());
    assertTrue(orderPayment.isVoided());
    assertEquals(authorizedAmount, orderPayment.getAuthorizedAmount());
    assertNotNull(orderPayment.getAttributes());
    assertEquals(attributes, orderPayment.getAttributes());
  }

  @Test
  public void orderPaymentEqualsTest()
  {
    String paymentId = "123";
    String paymentDiffId = "66";

    var orderPayment1 = OrderPayment.newBuilder().orderPaymentId(paymentId).authorizedAmount(new CurrencyAmount(currencyEUR, BigDecimal.TEN)).build();
    var orderPayment2 = OrderPayment.newBuilder().orderPaymentId(paymentId).authorizedAmount(new CurrencyAmount(currencyEUR, BigDecimal.TEN)).voided(true).build();
    var orderPayment3 = OrderPayment.newBuilder().orderPaymentId(paymentDiffId).authorizedAmount(new CurrencyAmount(currencyEUR, BigDecimal.TEN)).build();

    assertTrue(orderPayment1.equals(orderPayment2));
    assertFalse(orderPayment2.equals(orderPayment3));

  }

  @Test
  public void orderPaymentExceptionTest()
  {
    String paymentId = "123";
    assertThrows(NullPointerException.class, () -> OrderPayment.newBuilder().orderPaymentId(paymentId).authorizedAmount(null).build());
    assertThrows(NullPointerException.class, () -> OrderPayment.newBuilder().orderPaymentId(paymentId).tender(null).build());
    assertThrows(NullPointerException.class, () -> OrderPayment.newBuilder().orderPaymentId(paymentId).attributes(null).build());
  }

  @Test
  public void orderPaymentVoidPaymentAlreadyVoidedTest()
  {
    var payment = OrderPayment.newBuilder()
            .orderPaymentId("123")
            .authorizedAmount(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .voided(true)
            .tender(Tender.newBuilder().tenderId("1").build())
            .build();

    EcpException exception = assertThrows(EcpException.class, payment::voidPayment);
    assertEquals(OrdersText.orderVoidPaymentAlreadyVoided().getDefaultMessage(), exception.getMessage());
  }

  @Test
  public void orderPaymentVoidPaymentOkayTest()
  {
    var payment = OrderPayment.newBuilder()
            .orderPaymentId("123")
            .authorizedAmount(new CurrencyAmount(currencyEUR, BigDecimal.TEN))
            .voided(false)
            .tender(Tender.newBuilder().tenderId("1").build())
            .build();

    payment.voidPayment();
    assertTrue(payment.isVoided());
  }

}
