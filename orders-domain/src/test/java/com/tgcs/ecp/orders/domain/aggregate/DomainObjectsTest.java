package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.domain.valueobjects.TranslatedText;
import com.tgcs.ecp.orders.domain.valueobjects.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class DomainObjectsTest
{

  @Test
  public void catalogItemTest()
  {
    String catalogItemId = "123";
    String catalogId = "66";
    String languageCode = "en";
    String itemUnitDescription = "item description test";
    String uomUnitDescription = "one piece of item";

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
            .setAttributes(null)
            .setPriceEntryRequired(false)
            .setQuantityAllowed(false)
            .setQuantityChangeAllowed(false)
            .setQuantityRequired(false);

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
    assertNull(catalogItem.getAttributes());
    assertFalse(catalogItem.isPriceEntryRequired());
    assertFalse(catalogItem.isQuantityAllowed());
    assertFalse(catalogItem.isQuantityChangeAllowed());
    assertFalse(catalogItem.isQuantityRequired());
  }

  @Test
  public void catalogItemEqualsTest()
  {
    var item1 = new CatalogItem();
    var item2 = new CatalogItem();

    assertTrue(item1.equals(item2));

    item2.setItemId("123");

    assertFalse(item1.equals(item2));
  }

  @Test
  public void currencyAmountTest()
  {
    Currency usdCurrency = Currency.getInstance("USD");
    Currency eurCurrency = Currency.getInstance("EUR");
    BigDecimal valueSixtySix = BigDecimal.valueOf(66);

    var currencyAmount = new CurrencyAmount();

    assertNotNull(currencyAmount);
    assertEquals(eurCurrency, currencyAmount.getCurrency());
    assertEquals(BigDecimal.ZERO, currencyAmount.getAmount());

    currencyAmount
            .setCurrency(usdCurrency)
            .setAmount(valueSixtySix);

    assertEquals(usdCurrency, currencyAmount.getCurrency());
    assertEquals(valueSixtySix, currencyAmount.getAmount());
  }

  @Test
  public void currencyEqualsTest()
  {
    var currency1 = new CurrencyAmount();
    var currency2 = new CurrencyAmount();

    assertTrue(currency1.equals(currency2));

    currency2.setAmount(BigDecimal.TEN);

    assertFalse(currency1.equals(currency2));
  }

  @Test
  public void metadataTest()
  {
    String modelVersion = "Beta_but_really_final_2.0";
    OffsetDateTime dateTime = LocalDateTime.parse("1981-09-19T20:00:00.000", DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();
    String user = "BillGates";

    var metadata = new Metadata();

    assertNotNull(metadata);
    assertEquals("", metadata.getModelVersion());
    assertEquals(1, metadata.getEntityVersion());
    assertEquals("", metadata.getLastModificationUser());

    metadata.setModelVersion(modelVersion)
            .setLastModificationTimestamp(dateTime)
            .setCreationTimestamp(dateTime)
            .setLastModificationUser(user);

    assertNotNull(metadata);
    assertEquals(modelVersion, metadata.getModelVersion());
    assertEquals(dateTime, metadata.getLastModificationTimestamp());
    assertEquals(dateTime, metadata.getCreationTimestamp());
    assertEquals(user, metadata.getLastModificationUser());
  }

  @Test
  public void metadataEqualsTest()
  {
    var metadata1 = new Metadata();
    var metadata2 = new Metadata();

    assertTrue(metadata1.equals(metadata1));

    assertFalse(metadata1.equals(metadata2));
  }

  @Test
  public void nlsTextTest()
  {
    String italianLanguageCode = "it";
    String italianText = "mamma mia";
    String englishLanguageCode = "en";
    String englishText = "my mother";
    String frenchLanguageCode = "fr";
    String frenchText = "ma mère";

    var italianLocalizedTest = new TranslatedText().setLanguageCode(italianLanguageCode).setText(italianText);
    var englishLocalizedTest = new TranslatedText().setLanguageCode(englishLanguageCode).setText(englishText);

    var nlsText = new NLSText();

    var list = new ArrayList<TranslatedText>();
    list.add(italianLocalizedTest);
    list.add(englishLocalizedTest);

    assertNotNull(nlsText);
    nlsText.setTranslations(list);
    nlsText.addTranslation(frenchLanguageCode, frenchText);

    assertNotNull(nlsText);
    assertEquals(italianText, nlsText.getText(italianLanguageCode));
    assertEquals(englishText, nlsText.getText(englishLanguageCode));
    assertEquals(frenchText, nlsText.getText(frenchLanguageCode));
  }

  @Test
  public void nlsEqualsTest()
  {
    var nls1 = new NLSText();
    var nls2 = new NLSText();

    assertTrue(nls1.equals(nls2));
    nls2.addTranslation("it", "ciao");

    assertFalse(nls1.equals(nls2));
  }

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

    assertTrue(orderTotals1.equals(orderTotals2));

    orderTotals2.setGrossAmount(new CurrencyAmount().setAmount(BigDecimal.TEN));

    assertFalse(orderTotals1.equals(orderTotals2));
  }

  @Test
  public void taxTest()
  {
    Currency eurCurrency = Currency.getInstance("EUR");
    String taxGroup = "123";
    String taxRateType = "456";
    String taxIndicator = "66";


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
            .setAttributes(null);

    assertNotNull(tax);
    assertEquals(BigDecimal.TEN, tax.getTaxRate());
    assertEquals(taxRateType, tax.getRateType());
    assertEquals(taxGroup, tax.getTaxGroup());
    assertEquals(taxIndicator, tax.getIndicator());
    assertNull(tax.getAttributes());

  }
  
  @Test
  public void taxEqualsTest()
  {
    var tax1 = new Tax();
    var tax2 = new Tax();

    assertTrue(tax1.equals(tax2));

    tax2.setTaxGroup("123");

    assertFalse(tax1.equals(tax2));
  }

  @Test
  public void tenderTest()
  {
    String tenderId = "123";
    String languageCode = "it";
    String singleTenderDescription = "Italian Lira";
    NLSText tenderDescription = new NLSText()
            .setTranslations(Arrays.asList(
                    new TranslatedText()
                            .setLanguageCode(languageCode)
                            .setText(singleTenderDescription)
            ));
    String currencyCode = "USD";

    var tender = new Tender();

    assertNotNull(tender);
    assertEquals("", tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals("", tender.getCurrencyCode());
    assertEquals(HashMap.class, tender.getAttributes().getClass());

    tender.setTenderId(tenderId)
            .setDescription(tenderDescription)
            .setCurrencyCode(currencyCode);

    assertNotNull(tender);
    assertEquals(tenderId, tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals(singleTenderDescription, tender.getDescription().getText(languageCode));
    assertEquals(currencyCode, tender.getCurrencyCode());
  }

  @Test
  public void tenderEqualsTest()
  {
    var tender1 = new Tender();
    var tender2 = new Tender();

    assertTrue(tender1.equals(tender2));

    tender2.setTenderId("123");

    assertFalse(tender1.equals(tender2));
  }

  @Test
  public void unitOfMeasureTest()
  {
    var uom = new UnitOfMeasure();
    var nls = new NLSText();

    assertNotNull(uom);
    assertEquals("", uom.getUom());
    assertEquals(nls, uom.getDescription());

    String italianUom = "KG";
    String italianLanguageCode = "it";
    String italianText = "Chilogrammi";

    nls.addTranslation(italianLanguageCode, italianText);

    uom.setUom(italianUom)
            .setDescription(nls);

    assertNotNull(uom);
    assertEquals(italianUom, uom.getUom());
    assertEquals(italianText, uom.getDescription().getText(italianLanguageCode));
  }

  @Test
  public void uomEqualsTest()
  {
    var uom1 = new UnitOfMeasure();
    var uom2 = new UnitOfMeasure();

    assertTrue(uom1.equals(uom2));

    uom2.setUom("PIECE");

    assertFalse(uom1.equals(uom2));
  }




}
