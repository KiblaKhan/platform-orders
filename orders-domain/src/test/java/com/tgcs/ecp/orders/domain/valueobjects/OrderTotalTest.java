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
    var orderTotal = new OrderTotal();
    var currencyDefault = new CurrencyAmount();
    String euro = "EUR";
    String us = "USD";

    int itemCount = 10;

    var discountAmount = new CurrencyAmount()
            .setAmount(BigDecimal.ONE)
            .setCurrency(Currency.getInstance(euro));

    var amount = new CurrencyAmount()
            .setAmount(BigDecimal.TEN)
            .setCurrency(Currency.getInstance(euro));

    assertNotNull(orderTotal);
    assertEquals(currencyDefault, orderTotal.getDiscountAmount());
    assertEquals(currencyDefault, orderTotal.getNetAmount());
    assertEquals(currencyDefault, orderTotal.getGrossAmount());
    assertEquals(0, orderTotal.getItemCount());
    assertEquals(ArrayList.class, orderTotal.getTaxes().getClass());

    var taxAmount = new CurrencyAmount()
            .setAmount(BigDecimal.valueOf(5))
            .setCurrency(Currency.getInstance(us));

    String taxGroup = "group1";
    String indicator = "123";
    String rateType = "4566";

    var tax = new Tax()
            .setTaxAmount(taxAmount)
            .setTaxGroup(taxGroup)
            .setIndicator(indicator)
            .setRateType(rateType);

    orderTotal.setDiscountAmount(discountAmount)
            .setNetAmount(amount)
            .setGrossAmount(amount)
            .setItemCount(itemCount)
            .setTaxes(Arrays.asList(tax));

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
    var orderTotals1 = new OrderTotal();
    var orderTotals2 = new OrderTotal();

    assertTrue(orderTotals1.equals(orderTotals1));
    assertTrue(orderTotals1.equals(orderTotals2));

    orderTotals2.setGrossAmount(new CurrencyAmount().setAmount(BigDecimal.TEN));

    assertFalse(orderTotals1.equals(orderTotals2));
    assertFalse(orderTotals1.equals(null));
    assertNotEquals(orderTotals1.hashCode(), orderTotals2.hashCode());
  }

  @Test
  public void orderTotalExceptionTest()
  {
    var orderTotal = new OrderTotal();

    assertThrows(IllegalArgumentException.class, () -> orderTotal.setDiscountAmount(null));
    assertThrows(IllegalArgumentException.class, () -> orderTotal.setGrossAmount(null));
    assertThrows(IllegalArgumentException.class, () -> orderTotal.setNetAmount(null));
    assertThrows(IllegalArgumentException.class, () -> orderTotal.setTaxes(null));
  }
}
