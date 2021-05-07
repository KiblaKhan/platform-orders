package com.tgcs.ecp.orders.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class TaxTest
{
  @Test
  public void taxTest()
  {
    Currency eurCurrency = Currency.getInstance("EUR");
    CurrencyAmount amount = CurrencyAmount.newBuilder().amount(BigDecimal.TEN).currency(eurCurrency).build();
    String taxGroup = "123";
    String taxRateType = "456";
    String taxIndicator = "66";
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");

    var tax = Tax.newBuilder().build();

    assertNotNull(tax);
    assertEquals(BigDecimal.ZERO, tax.getTaxRate());
    assertEquals("", tax.getRateType());
    assertEquals("", tax.getTaxGroup());
    assertEquals("", tax.getIndicator());
    assertEquals(HashMap.class, tax.getAttributes().getClass());

    tax = Tax.newBuilder()
            .taxRate(BigDecimal.TEN)
            .rateType(taxRateType)
            .taxGroup(taxGroup)
            .indicator(taxIndicator)
            .taxAmount(amount)
            .attributes(attributes)
            .build();

    assertNotNull(tax);
    assertEquals(BigDecimal.TEN, tax.getTaxRate());
    assertEquals(taxRateType, tax.getRateType());
    assertEquals(taxGroup, tax.getTaxGroup());
    assertEquals(taxIndicator, tax.getIndicator());
    assertEquals(amount, tax.getTaxAmount());
    assertEquals(attributes, tax.getAttributes());

  }

  @Test
  public void taxEqualsTest()
  {
    var tax1 = Tax.newBuilder().build();
    var tax2 = Tax.newBuilder().build();

    assertTrue(tax1.equals(tax2));

    tax2 = Tax.newBuilder().taxGroup("123").build();

    assertFalse(tax1.equals(tax2));
    assertFalse(tax1.equals(null));
    assertNotEquals(tax1.hashCode(), tax2.hashCode());
  }

  @Test
  public void taxExceptionTest()
  {
    assertThrows(IllegalArgumentException.class, () -> Tax.newBuilder().taxAmount(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tax.newBuilder().taxRate(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tax.newBuilder().rateType(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tax.newBuilder().taxGroup(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tax.newBuilder().indicator(null).build());
    assertThrows(IllegalArgumentException.class, () -> Tax.newBuilder().attributes(null).build());
  }
}
