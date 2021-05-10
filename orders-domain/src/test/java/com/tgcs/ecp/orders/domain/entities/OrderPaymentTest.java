package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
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
  @Test
  public void orderPaymentTest()
  {
    OrderPaymentId paymentId = new OrderPaymentId("123");
    TenderId tenderId = new TenderId("66");
    var tender = Tender.newBuilder().tenderId(tenderId).build();
    var authorizedAmount = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN);
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(paymentId)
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

    var orderPayment1 = OrderPayment.newBuilder().orderPaymentId(new OrderPaymentId(paymentId)).build();
    var orderPayment2 = OrderPayment.newBuilder().orderPaymentId(new OrderPaymentId(paymentId)).voided(true).build();
    var orderPayment3 = OrderPayment.newBuilder().orderPaymentId(new OrderPaymentId(paymentDiffId)).build();

    assertTrue(orderPayment1.equals(orderPayment2));
    assertFalse(orderPayment2.equals(orderPayment3));

  }

  @Test
  public void orderPaymentExceptionTest()
  {
    String paymentId = "123";
    assertThrows(NullPointerException.class, () -> OrderPayment.newBuilder().orderPaymentId(new OrderPaymentId(paymentId)).authorizedAmount(null).build());
    assertThrows(NullPointerException.class, () -> OrderPayment.newBuilder().orderPaymentId(new OrderPaymentId(paymentId)).tender(null).build());
    assertThrows(NullPointerException.class, () -> OrderPayment.newBuilder().orderPaymentId(new OrderPaymentId(paymentId)).attributes(null).build());
  }
}
