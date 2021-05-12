package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
public class CurrencyAmountTest
{
  @Test
  public void currencyAmountTest()
  {
    Currency usdCurrency = Currency.getInstance("USD");
    Currency eurCurrency = Currency.getInstance("EUR");
    BigDecimal valueSixtySix = BigDecimal.valueOf(66);

    var currencyAmount = new CurrencyAmount(eurCurrency, BigDecimal.ZERO);

    assertNotNull(currencyAmount);
    assertEquals(eurCurrency, currencyAmount.getCurrency());
    assertEquals(BigDecimal.ZERO, currencyAmount.getAmount());

    currencyAmount = new CurrencyAmount(usdCurrency, valueSixtySix);

    assertEquals(usdCurrency, currencyAmount.getCurrency());
    assertEquals(valueSixtySix, currencyAmount.getAmount());
  }

  @Test
  public void currencyEqualsTest()
  {
    var currency1 = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);
    var currency2 = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO);

    assertTrue(currency1.equals(currency2));
    assertEquals(currency1.hashCode(), currency2.hashCode());

    currency2 = new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN);

    assertFalse(currency1.equals(currency2));
    assertFalse(currency1.equals(null));
    assertNotEquals(currency1.hashCode(), currency2.hashCode());
  }

  @Test
  public void currencyExceptionTest()
  {
    assertThrows(NullPointerException.class, () -> new CurrencyAmount(Currency.getInstance("EUR"), null));
    assertThrows(NullPointerException.class, () -> new CurrencyAmount(null, BigDecimal.ZERO));
    assertThrows(NullPointerException.class, () -> new CurrencyAmount(null, null));
  }
}
