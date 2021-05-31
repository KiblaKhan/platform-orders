package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class OrderTotalTest
{
  @Test
  public void orderTotalTest()
  {
    var orderTotal = OrderTotal.newBuilder().build();
    var currencyDefault = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
    String euro = "EUR";
    String us = "USD";

    int itemCount = 10;


    var discountAmount = new CurrencyAmount(Currency.getInstance(euro), BigDecimal.ONE);

    var amount = new CurrencyAmount(Currency.getInstance(euro), BigDecimal.TEN);

    assertNotNull(orderTotal);
    assertEquals(currencyDefault, orderTotal.getDiscountAmount());
    assertEquals(currencyDefault, orderTotal.getAmount());
    assertEquals(currencyDefault, orderTotal.getAmountWithoutTax());
    assertEquals(0, orderTotal.getItemCount());
    assertNotNull(orderTotal.getTaxes());

    var taxAmount = new CurrencyAmount(Currency.getInstance(us), BigDecimal.valueOf(5));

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
            .amountWithoutTax(amount)
            .amount(amount)
            .itemCount(itemCount)
            .taxes(Arrays.asList(tax))
            .build();

    assertNotNull(orderTotal);
    assertEquals(discountAmount, orderTotal.getDiscountAmount());
    assertEquals(amount, orderTotal.getAmount());
    assertEquals(amount, orderTotal.getAmountWithoutTax());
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

    orderTotals2  = OrderTotal.newBuilder().amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN)).build();

    assertFalse(orderTotals1.equals(orderTotals2));
    assertFalse(orderTotals1.equals(null));
    assertNotEquals(orderTotals1.hashCode(), orderTotals2.hashCode());
  }

  @Test
  public void orderTotalExceptionTest()
  {
    assertThrows(NullPointerException.class, () -> OrderTotal.newBuilder().discountAmount(null).build());
    assertThrows(NullPointerException.class, () -> OrderTotal.newBuilder().amountWithoutTax(null).build());
    assertThrows(NullPointerException.class, () -> OrderTotal.newBuilder().amount(null).build());
    assertThrows(NullPointerException.class, () -> OrderTotal.newBuilder().taxes(null).build());
  }
}
