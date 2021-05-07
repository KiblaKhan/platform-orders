package com.tgcs.ecp.orders.domain.valueobjects;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class OrderTotalTest
{
  @Test
  public void orderTotalTest()
  {
    var orderTotal = OrderTotal.newBuilder().build();
    var currencyDefault = CurrencyAmount.newBuilder().build();
    String euro = "EUR";
    String us = "USD";

    int itemCount = 10;


    var discountAmount = CurrencyAmount.newBuilder().amount(BigDecimal.ONE).currency(Currency.getInstance(euro)).build();

    var amount = CurrencyAmount.newBuilder().amount(BigDecimal.TEN).currency(Currency.getInstance(euro)).build();

    assertNotNull(orderTotal);
    assertEquals(currencyDefault, orderTotal.getDiscountAmount());
    assertEquals(currencyDefault, orderTotal.getNetAmount());
    assertEquals(currencyDefault, orderTotal.getGrossAmount());
    assertEquals(0, orderTotal.getItemCount());
    assertEquals(ArrayList.class, orderTotal.getTaxes().getClass());

    var taxAmount = CurrencyAmount.newBuilder().amount(BigDecimal.valueOf(5)).currency(Currency.getInstance(us)).build();

    String taxGroup = "group1";
    String indicator = "123";
    String rateType = "4566";

    var tax = Tax.newBuilder()
            .taxAmount(taxAmount)
            .taxGroup(taxGroup)
            .indicator(indicator)
            .rateType(rateType)
            .build();

    orderTotal = OrderTotal.newBuilder()
            .discountAmount(discountAmount)
            .grossAmount(amount)
            .netAmount(amount)
            .itemCount(itemCount)
            .taxes(Arrays.asList(tax))
            .build();

    assertNotNull(orderTotal);
    assertEquals(discountAmount, orderTotal.getDiscountAmount());
    assertEquals(amount, orderTotal.getNetAmount());
    assertEquals(amount, orderTotal.getGrossAmount());
    assertEquals(itemCount, orderTotal.getItemCount());
    assertNotNull(orderTotal.getTaxes().get(0));
    assertEquals(tax, orderTotal.getTaxes().get(0));
  }

  @Test
  public void orderTotalEqualsTest()
  {
    var orderTotals1 = OrderTotal.newBuilder().build();
    var orderTotals2 = OrderTotal.newBuilder().build();

    assertTrue(orderTotals1.equals(orderTotals1));
    assertTrue(orderTotals1.equals(orderTotals2));

    orderTotals2  = OrderTotal.newBuilder().grossAmount(CurrencyAmount.newBuilder().amount(BigDecimal.TEN).build()).build();

    assertFalse(orderTotals1.equals(orderTotals2));
    assertFalse(orderTotals1.equals(null));
    assertNotEquals(orderTotals1.hashCode(), orderTotals2.hashCode());
  }

  @Test
  public void orderTotalExceptionTest()
  {
    assertThrows(IllegalArgumentException.class, () -> OrderTotal.newBuilder().discountAmount(null).build());
    assertThrows(IllegalArgumentException.class, () -> OrderTotal.newBuilder().grossAmount(null).build());
    assertThrows(IllegalArgumentException.class, () -> OrderTotal.newBuilder().netAmount(null).build());
    assertThrows(IllegalArgumentException.class, () -> OrderTotal.newBuilder().taxes(null).build());
  }
}
