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


    NLSText itemDescription = NLSText.newBuilder().translations(Arrays.asList(
            TranslatedText.newBuilder().languageCode(languageCode).text(itemUnitDescription).build())).build();
    NLSText uomDescription = NLSText.newBuilder().translations(Arrays.asList(
            TranslatedText.newBuilder().languageCode(languageCode).text(uomUnitDescription).build())).build();
    List<String> aliases = List.of("ciao", "pizza", "test");
    var priceChangeMaxAmount = CurrencyAmount.newBuilder().amount(BigDecimal.TEN).currency(Currency.getInstance("EUR")).build();
    var priceChangeMinAmount = CurrencyAmount.newBuilder().amount(BigDecimal.ZERO).currency(Currency.getInstance("USD")).build();
    UnitOfMeasure unitOfMeasure = UnitOfMeasure.newBuilder().uom("PIECE").description(uomDescription).build();

    var catalogItem = CatalogItem.newBuilder().build();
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
    assertEquals(0, catalogItem.getCustomerMinimumAge());
    assertEquals(0, catalogItem.getOperatorMinimumAge());
    assertEquals(ArrayList.class, catalogItem.getLinkedItems().getClass());
    assertFalse(catalogItem.isDepositItem());
    assertEquals(HashMap.class, catalogItem.getAttributes().getClass());

    catalogItem = CatalogItem.newBuilder()
            .itemId(catalogItemId)
            .catalogId(catalogId)
            .description(itemDescription)
            .blockedForSale(true)
            .customerMinimumAge(21)
            .operatorMinimumAge(10)
            .depositItem(false)
            .maximumQuantity(BigDecimal.valueOf(100))
            .minimumQuantity(BigDecimal.valueOf(5))
            .aliases(aliases)
            .priceChangeAllowed(false)
            .priceChangeMaximumAmount(priceChangeMaxAmount)
            .priceChangeMinimumAmount(priceChangeMinAmount)
            .salesUnitOfMeasure(unitOfMeasure)
            .priceEntryRequired(false)
            .quantityAllowed(false)
            .quantityChangeAllowed(false)
            .quantityRequired(false)
            .linkedItems(Arrays.asList(linkedItem1))
            .attributes(attributes)
            .build();

    assertNotNull(catalogItem);
    assertEquals(catalogItemId, catalogItem.getItemId());
    assertEquals(catalogId, catalogItem.getCatalogId());
    assertEquals(itemDescription, catalogItem.getDescription());
    assertEquals(itemUnitDescription, catalogItem.getDescription().getText(languageCode));
    assertTrue(catalogItem.isBlockedForSale());
    assertEquals(21, catalogItem.getCustomerMinimumAge());
    assertEquals(10, catalogItem.getOperatorMinimumAge());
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
    var item1 = CatalogItem.newBuilder().build();
    var item2 = CatalogItem.newBuilder().build();

    assertTrue(item1.equals(item2));
    assertEquals(item1.hashCode(), item2.hashCode());

    item2 = CatalogItem.newBuilder().itemId("123").build();

    assertFalse(item1.equals(item2));
    assertFalse(item1.equals(null));
    assertNotEquals(item1.hashCode(), item2.hashCode());
  }

  @Test
  public void catalogItemExceptionTest()
  {
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().catalogId(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().itemId(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().description(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().aliases(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().minimumQuantity(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().maximumQuantity(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().salesUnitOfMeasure(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().priceChangeMinimumAmount(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().priceChangeMaximumAmount(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().linkedItems(null).build());
    assertThrows(IllegalArgumentException.class, () -> CatalogItem.newBuilder().attributes(null).build());
  }

}
