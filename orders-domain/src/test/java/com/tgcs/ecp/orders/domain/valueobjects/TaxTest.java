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
    CurrencyAmount amount = new CurrencyAmount().setAmount(BigDecimal.TEN).setCurrency(eurCurrency);
    String taxGroup = "123";
    String taxRateType = "456";
    String taxIndicator = "66";
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");

    var tax = new Tax();

    assertNotNull(tax);
    assertEquals(BigDecimal.ZERO, tax.getTaxRate());
    assertEquals("", tax.getRateType());
    assertEquals("", tax.getTaxGroup());
    assertEquals("", tax.getIndicator());
    assertEquals(HashMap.class, tax.getAttributes().getClass());

    tax.setTaxRate(BigDecimal.TEN)
            .setRateType(taxRateType)
            .setTaxGroup(taxGroup)
            .setIndicator(taxIndicator)
            .setTaxAmount(amount)
            .setAttributes(attributes);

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
    var tax1 = new Tax();
    var tax2 = new Tax();

    assertTrue(tax1.equals(tax2));

    tax2.setTaxGroup("123");

    assertFalse(tax1.equals(tax2));
    assertFalse(tax1.equals(null));
    assertNotEquals(tax1.hashCode(), tax2.hashCode());

  }

  @Test
  public void taxExceptionTest()
  {
    var tax = new Tax();

    assertThrows(IllegalArgumentException.class, () -> tax.setTaxAmount(null));
    assertThrows(IllegalArgumentException.class, () -> tax.setTaxRate(null));
    assertThrows(IllegalArgumentException.class, () -> tax.setRateType(null));
    assertThrows(IllegalArgumentException.class, () -> tax.setTaxGroup(null));
    assertThrows(IllegalArgumentException.class, () -> tax.setIndicator(null));
    assertThrows(IllegalArgumentException.class, () -> tax.setAttributes(null));
  }
}
