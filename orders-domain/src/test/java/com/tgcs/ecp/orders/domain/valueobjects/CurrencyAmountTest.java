package com.tgcs.ecp.orders.domain.valueobjects;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class CurrencyAmountTest
{
  @Test
  public void currencyAmountTest()
  {
    Currency usdCurrency = Currency.getInstance("USD");
    Currency eurCurrency = Currency.getInstance("EUR");
    BigDecimal valueSixtySix = BigDecimal.valueOf(66);

    var currencyAmount = CurrencyAmount.newBuilder().build();

    assertNotNull(currencyAmount);
    assertEquals(eurCurrency, currencyAmount.getCurrency());
    assertEquals(BigDecimal.ZERO, currencyAmount.getAmount());

    currencyAmount = CurrencyAmount.newBuilder().amount(valueSixtySix).currency(usdCurrency).build();

    assertEquals(usdCurrency, currencyAmount.getCurrency());
    assertEquals(valueSixtySix, currencyAmount.getAmount());
  }

  @Test
  public void currencyEqualsTest()
  {
    var currency1 = CurrencyAmount.newBuilder().build();
    var currency2 = CurrencyAmount.newBuilder().build();

    assertTrue(currency1.equals(currency2));
    assertEquals(currency1.hashCode(), currency2.hashCode());

    currency2 = CurrencyAmount.newBuilder().amount(BigDecimal.TEN).build();

    assertFalse(currency1.equals(currency2));
    assertFalse(currency1.equals(null));
    assertNotEquals(currency1.hashCode(), currency2.hashCode());
  }

  @Test
  public void currencyExceptionTest()
  {
    var currency = CurrencyAmount.newBuilder().build();

    assertThrows(IllegalArgumentException.class, () -> CurrencyAmount.newBuilder().amount(null).build());
    assertThrows(IllegalArgumentException.class, () -> CurrencyAmount.newBuilder().currency(null).build());
  }
}
