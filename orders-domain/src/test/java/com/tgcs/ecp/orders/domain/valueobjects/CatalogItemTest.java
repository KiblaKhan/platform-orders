package com.tgcs.ecp.orders.domain.valueobjects;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class CatalogItemTest
{
  @Test
  public void catalogItemTest()
  {
    String catalogItemId = "123";
    String catalogId = "66";
    String languageCode = "en";
    String itemUnitDescription = "item description test";
    String uomUnitDescription = "one piece of item";
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");
    String linkedItem1 = "0988433123";


    NLSText itemDescription = new NLSText()
            .setTranslations(Arrays.asList(
                    new TranslatedText()
                            .setLanguageCode(languageCode)
                            .setText(itemUnitDescription)
            ));
    NLSText uomDescription = new NLSText()
            .setTranslations(Arrays.asList(
                    new TranslatedText()
                            .setLanguageCode(languageCode)
                            .setText(uomUnitDescription)
            ));
    List<String> aliases = List.of("ciao", "pizza", "test");
    CurrencyAmount priceChangeMaxAmount = new CurrencyAmount().setAmount(BigDecimal.TEN).setCurrency(Currency.getInstance("EUR"));
    CurrencyAmount priceChangeMinAmount = new CurrencyAmount().setAmount(BigDecimal.ZERO).setCurrency(Currency.getInstance("USD"));
    UnitOfMeasure unitOfMeasure = new UnitOfMeasure().setUom("PIECE").setDescription(uomDescription);

    var catalogItem = new CatalogItem();
    assertNotNull(catalogItem);

    assertEquals("", catalogItem.getCatalogId());
    assertEquals("", catalogItem.getItemId());
    assertEquals(NLSText.class, catalogItem.getDescription().getClass());
    assertEquals(ArrayList.class, catalogItem.getAliases().getClass());
    assertFalse(catalogItem.isQuantityRequired());
    assertFalse(catalogItem.isQuantityAllowed());
    assertEquals(BigDecimal.ZERO, catalogItem.getMinimumQuantity());
    assertEquals(BigDecimal.TEN, catalogItem.getMaximumQuantity());
    assertFalse(catalogItem.isQuantityChangeAllowed());
    assertEquals(UnitOfMeasure.class, catalogItem.getSalesUnitOfMeasure().getClass());
    assertEquals(NLSText.class, catalogItem.getSalesUnitOfMeasure().getDescription().getClass());
    assertFalse(catalogItem.isPriceEntryRequired());
    assertFalse(catalogItem.isPriceChangeAllowed());
    assertEquals(CurrencyAmount.class, catalogItem.getPriceChangeMaximumAmount().getClass());
    assertEquals(CurrencyAmount.class, catalogItem.getPriceChangeMinimumAmount().getClass());
    assertEquals(BigDecimal.ZERO, catalogItem.getPriceChangeMaximumAmount().getAmount());
    assertEquals(BigDecimal.ZERO, catalogItem.getPriceChangeMinimumAmount().getAmount());
    assertEquals(Currency.getInstance("EUR"), catalogItem.getPriceChangeMaximumAmount().getCurrency());
    assertEquals(Currency.getInstance("EUR"), catalogItem.getPriceChangeMinimumAmount().getCurrency());
    assertFalse(catalogItem.isBlockedForSale());
    assertEquals(BigDecimal.ZERO, catalogItem.getCustomerMinimumAge());
    assertEquals(BigDecimal.ZERO, catalogItem.getOperatorMinimumAge());
    assertEquals(ArrayList.class, catalogItem.getLinkedItems().getClass());
    assertFalse(catalogItem.isDepositItem());
    assertEquals(HashMap.class, catalogItem.getAttributes().getClass());


    catalogItem.setItemId(catalogItemId)
            .setCatalogId(catalogId)
            .setDescription(itemDescription)
            .setBlockedForSale(true)
            .setCustomerMinimumAge(BigDecimal.valueOf(21))
            .setOperatorMinimumAge(BigDecimal.TEN)
            .setDepositItem(false)
            .setMaximumQuantity(BigDecimal.valueOf(100))
            .setMinimumQuantity(BigDecimal.valueOf(5))
            .setAliases(aliases)
            .setPriceChangeAllowed(false)
            .setPriceChangeMaximumAmount(priceChangeMaxAmount)
            .setPriceChangeMinimumAmount(priceChangeMinAmount)
            .setSalesUnitOfMeasure(unitOfMeasure)
            .setPriceEntryRequired(false)
            .setQuantityAllowed(false)
            .setQuantityChangeAllowed(false)
            .setQuantityRequired(false)
            .setLinkedItems(Arrays.asList(linkedItem1))
            .setAttributes(attributes);

    assertNotNull(catalogItem);
    assertEquals(catalogItemId, catalogItem.getItemId());
    assertEquals(catalogId, catalogItem.getCatalogId());
    assertEquals(itemDescription, catalogItem.getDescription());
    assertEquals(itemUnitDescription, catalogItem.getDescription().getText(languageCode));
    assertTrue(catalogItem.isBlockedForSale());
    assertEquals(BigDecimal.valueOf(21), catalogItem.getCustomerMinimumAge());
    assertEquals(BigDecimal.TEN, catalogItem.getOperatorMinimumAge());
    assertFalse(catalogItem.isDepositItem());
    assertEquals(BigDecimal.valueOf(100), catalogItem.getMaximumQuantity());
    assertEquals(BigDecimal.valueOf(5), catalogItem.getMinimumQuantity());
    assertEquals(aliases, catalogItem.getAliases());
    assertFalse(catalogItem.isPriceChangeAllowed());
    assertEquals(priceChangeMaxAmount, catalogItem.getPriceChangeMaximumAmount());
    assertEquals(priceChangeMinAmount, catalogItem.getPriceChangeMinimumAmount());
    assertEquals(unitOfMeasure, catalogItem.getSalesUnitOfMeasure());
    assertEquals(uomUnitDescription, catalogItem.getSalesUnitOfMeasure().getDescription().getText(languageCode));
    assertEquals(attributes, catalogItem.getAttributes());
    assertFalse(catalogItem.isPriceEntryRequired());
    assertFalse(catalogItem.isQuantityAllowed());
    assertFalse(catalogItem.isQuantityChangeAllowed());
    assertFalse(catalogItem.isQuantityRequired());
    assertEquals(Arrays.asList(linkedItem1), catalogItem.getLinkedItems());
  }

  @Test
  public void catalogItemEqualsTest()
  {
    var item1 = new CatalogItem();
    var item2 = new CatalogItem();

    assertTrue(item1.equals(item2));
    assertEquals(item1.hashCode(), item2.hashCode());

    item2.setItemId("123");

    assertFalse(item1.equals(item2));
    assertFalse(item1.equals(null));
    assertNotEquals(item1.hashCode(), item2.hashCode());
  }

  @Test
  public void catalogItemExceptionTest()
  {
    var catalogItem = new CatalogItem();

    assertThrows(IllegalArgumentException.class, () -> catalogItem.setCatalogId(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setItemId(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setDescription(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setAliases(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setMinimumQuantity(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setMaximumQuantity(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setSalesUnitOfMeasure(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setPriceChangeMinimumAmount(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setPriceChangeMaximumAmount(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setCustomerMinimumAge(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setOperatorMinimumAge(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setLinkedItems(null));
    assertThrows(IllegalArgumentException.class, () -> catalogItem.setAttributes(null));
  }

}
