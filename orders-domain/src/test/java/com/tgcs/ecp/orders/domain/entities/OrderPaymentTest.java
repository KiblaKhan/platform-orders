package com.tgcs.ecp.orders.domain.entities;

import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class OrderPaymentTest
{
  @Test
  public void orderPaymentTest()
  {
    String paymentId = "123";
    String tenderId = "66";
    var tender = Tender.newBuilder().tenderId(tenderId).build();
    var authorizedAmount = CurrencyAmount.newBuilder().amount(BigDecimal.TEN).build();
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var orderPayment = new OrderPayment(new OrderPaymentId(paymentId));

    assertNotNull(orderPayment);

    orderPayment.setVoided(true)
            .setTender(tender)
            .setAuthorizedAmount(authorizedAmount)
            .setAttributes(attributes);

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

    var orderPayment1 = new OrderPayment(new OrderPaymentId(paymentId));
    var orderPayment2 = new OrderPayment(new OrderPaymentId(paymentId));
    var orderPayment3 = new OrderPayment(new OrderPaymentId(paymentDiffId));

    orderPayment2.setVoided(true);

    assertTrue(orderPayment1.equals(orderPayment2));
    assertFalse(orderPayment2.equals(orderPayment3));

  }

  @Test
  public void orderPaymentExceptionTest()
  {
    String paymentId = "123";
    var orderPayment = new OrderPayment(new OrderPaymentId(paymentId));

    assertThrows(IllegalArgumentException.class, () -> orderPayment.setAuthorizedAmount(null));
    assertThrows(IllegalArgumentException.class, () -> orderPayment.setTender(null));
    assertThrows(IllegalArgumentException.class, () -> orderPayment.setAttributes(null));
  }
}
