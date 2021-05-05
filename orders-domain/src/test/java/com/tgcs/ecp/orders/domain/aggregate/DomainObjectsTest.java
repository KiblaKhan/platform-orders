package com.tgcs.ecp.orders.domain.aggregate;

import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
public class DomainObjectsTest
{
  @Test
  public void orderItemTest()
  {
    String itemId = "66";
    var orderItem = new OrderItem(new OrderItemId(itemId));

    var catalogItem = new CatalogItem();
    var quantity = BigDecimal.TEN;
    var currency = new CurrencyAmount().setAmount(BigDecimal.ONE);
    var tax = new Tax();
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    assertNotNull(orderItem);

    orderItem.setItem(catalogItem)
            .setQuantity(quantity)
            .setVoided(true)
            .setUnitPrice(currency)
            .setGrossAmount(currency)
            .setNetAmount(currency)
            .setTaxes(Arrays.asList(tax))
            .setAttributes(attributes);

    assertNotNull(orderItem);

    assertEquals(itemId, orderItem.getId().toString());
    assertEquals(quantity, orderItem.getQuantity());
    assertEquals(catalogItem, orderItem.getItem());
    assertEquals(currency, orderItem.getUnitPrice());
    assertEquals(currency, orderItem.getGrossAmount());
    assertEquals(currency, orderItem.getNetAmount());
    assertTrue(orderItem.isVoided());
    assertNotNull(orderItem.getTaxes().get(0));
    assertEquals(tax, orderItem.getTaxes().get(0));
    assertNotNull(orderItem.getAttributes());
    assertEquals(attributes, orderItem.getAttributes());
  }

  @Test
  public void orderItemEqualsTest()
  {
    String itemId = "123";
    String itemDiffId = "66";
    var orderItem1 = new OrderItem(new OrderItemId(itemId));
    var orderItem2 = new OrderItem(new OrderItemId(itemId));
    var orderItem3 = new OrderItem(new OrderItemId(itemDiffId));

    orderItem2.setVoided(true);

    assertTrue(orderItem1.equals(orderItem2));
    assertFalse(orderItem3.equals(orderItem2));
  }

  @Test
  public void orderItemExceptionTest()
  {
    String itemId = "123";
    var orderItem = new OrderItem(new OrderItemId(itemId));

    assertThrows(RuntimeException.class, () -> orderItem.setItem(null));
    assertThrows(RuntimeException.class, () -> orderItem.setUnitPrice(null));
    assertThrows(RuntimeException.class, () -> orderItem.setQuantity(null));
    assertThrows(RuntimeException.class, () -> orderItem.setGrossAmount(null));
    assertThrows(RuntimeException.class, () -> orderItem.setNetAmount(null));
    assertThrows(RuntimeException.class, () -> orderItem.setAttributes(null));
    assertThrows(RuntimeException.class, () -> orderItem.setTaxes(null));
  }

  @Test
  public void orderPaymentTest()
  {
    String paymentId = "123";
    String tenderId = "66";
    var tender = new Tender().setTenderId(tenderId);
    var authorizedAmount = new CurrencyAmount().setAmount(BigDecimal.TEN);
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var orderPayment = new OrderPayment(new OrderPaymentId(paymentId));

    assertNotNull(orderPayment);

    orderPayment.setVoided(true)
            .setTender(tender)
            .setAuthorizedAmount(authorizedAmount)
            .setAttributes(attributes);

    assertNotNull(orderPayment);
    assertEquals(tender, orderPayment.getTender());
    assertTrue(orderPayment.isVoided());
    assertEquals(authorizedAmount, orderPayment.getAuthorizedAmount());
    assertNotNull(orderPayment.getAttributes());
    assertEquals(attributes, orderPayment.getAttributes());
  }
  
  @Test
  public void orderPaymentEqualsTest()
  {
    String paymentId = "123";
    String paymentDiffId = "66";

    var orderPayment1 = new OrderPayment(new OrderPaymentId(paymentId));
    var orderPayment2 = new OrderPayment(new OrderPaymentId(paymentId));
    var orderPayment3 = new OrderPayment(new OrderPaymentId(paymentDiffId));

    orderPayment2.setVoided(true);

    assertTrue(orderPayment1.equals(orderPayment2));
    assertFalse(orderPayment2.equals(orderPayment3));

  }

  @Test
  public void orderPaymentExceptionTest()
  {
    String paymentId = "123";
    var orderPayment = new OrderPayment(new OrderPaymentId(paymentId));

    assertThrows(RuntimeException.class, () -> orderPayment.setAuthorizedAmount(null));
    assertThrows(RuntimeException.class, () -> orderPayment.setTender(null));
    assertThrows(RuntimeException.class, () -> orderPayment.setAttributes(null));
  }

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

    assertThrows(RuntimeException.class, () -> catalogItem.setCatalogId(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setItemId(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setDescription(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setAliases(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setMinimumQuantity(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setMaximumQuantity(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setSalesUnitOfMeasure(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setPriceChangeMinimumAmount(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setPriceChangeMaximumAmount(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setCustomerMinimumAge(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setOperatorMinimumAge(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setLinkedItems(null));
    assertThrows(RuntimeException.class, () -> catalogItem.setAttributes(null));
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
    assertEquals(currency1.hashCode(), currency2.hashCode());

    currency2.setAmount(BigDecimal.TEN);

    assertFalse(currency1.equals(currency2));
    assertFalse(currency1.equals(null));
    assertNotEquals(currency1.hashCode(), currency2.hashCode());
  }

  @Test
  public void currencyExceptionTest()
  {
    var currency = new CurrencyAmount();

    assertThrows(RuntimeException.class, () -> currency.setAmount(null));
    assertThrows(RuntimeException.class, () -> currency.setCurrency(null));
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
    OffsetDateTime now = OffsetDateTime.now();
    OffsetDateTime dateTime = LocalDateTime.parse("1981-09-19T20:00:00.000", DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();

    metadata1.setCreationTimestamp(now);
    metadata1.setLastModificationTimestamp(now);
    metadata1.setModelVersion("test");
    metadata1.setEntityVersion(66);

    metadata2.setCreationTimestamp(now);
    metadata2.setLastModificationTimestamp(now);
    metadata2.setModelVersion("test");
    metadata2.setEntityVersion(66);

    assertTrue(metadata1.equals(metadata1));
    assertTrue(metadata1.equals(metadata2));
    assertEquals(metadata1.hashCode(), metadata2.hashCode());

    metadata2.setLastModificationTimestamp(dateTime);

    assertFalse(metadata1.equals(metadata2));
    assertFalse(metadata1.equals(null));
    assertNotEquals(metadata1.hashCode(), metadata2.hashCode());
  }

  @Test
  public void metadataExceptionTest()
  {
    var metadata = new Metadata();

    assertThrows(RuntimeException.class, () -> metadata.setModelVersion(null));
    assertThrows(RuntimeException.class, () -> metadata.setCreationTimestamp(null));
    assertThrows(RuntimeException.class, () -> metadata.setLastModificationTimestamp(null));
    assertThrows(RuntimeException.class, () -> metadata.setLastModificationUser(null));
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
    assertEquals(list, nlsText.getTranslations());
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
    assertFalse(nls1.equals(null));
    assertNotEquals(nls1.hashCode(), nls2.hashCode());
  }

  @Test
  public void nlsExceptionTest()
  {
    var nls = new NLSText();

    assertThrows(RuntimeException.class, () -> nls.setTranslations(null));
    assertThrows(RuntimeException.class, () -> nls.addTranslation(null, ""));
    assertThrows(RuntimeException.class, () -> nls.addTranslation("", null));
    assertThrows(RuntimeException.class, () -> nls.addTranslation(null, null));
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

    assertThrows(RuntimeException.class, () -> orderTotal.setDiscountAmount(null));
    assertThrows(RuntimeException.class, () -> orderTotal.setGrossAmount(null));
    assertThrows(RuntimeException.class, () -> orderTotal.setNetAmount(null));
    assertThrows(RuntimeException.class, () -> orderTotal.setTaxes(null));
  }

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

    assertThrows(RuntimeException.class, () -> tax.setTaxAmount(null));
    assertThrows(RuntimeException.class, () -> tax.setTaxRate(null));
    assertThrows(RuntimeException.class, () -> tax.setRateType(null));
    assertThrows(RuntimeException.class, () -> tax.setTaxGroup(null));
    assertThrows(RuntimeException.class, () -> tax.setIndicator(null));
    assertThrows(RuntimeException.class, () -> tax.setAttributes(null));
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
    HashMap<String, Object> attributes = new HashMap<>();
    attributes.put("ciao", "test");


    var tender = new Tender();

    assertNotNull(tender);
    assertEquals("", tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals("", tender.getCurrencyCode());
    assertEquals(HashMap.class, tender.getAttributes().getClass());

    tender.setTenderId(tenderId)
            .setDescription(tenderDescription)
            .setCurrencyCode(currencyCode)
            .setAttributes(attributes);

    assertNotNull(tender);
    assertEquals(tenderId, tender.getTenderId());
    assertEquals(NLSText.class, tender.getDescription().getClass());
    assertEquals(singleTenderDescription, tender.getDescription().getText(languageCode));
    assertEquals(currencyCode, tender.getCurrencyCode());
    assertNotNull(tender.getAttributes());
    assertEquals(attributes, tender.getAttributes());
  }

  @Test
  public void tenderEqualsTest()
  {
    var tender1 = new Tender();
    var tender2 = new Tender();

    assertTrue(tender1.equals(tender2));

    tender2.setTenderId("123");

    assertFalse(tender1.equals(tender2));
    assertFalse(tender1.equals(null));
    assertNotEquals(tender1.hashCode(), tender2.hashCode());
  }

  @Test
  public void tenderExceptionTest()
  {
    var tender = new Tender();

    assertThrows(RuntimeException.class, () -> tender.setTenderId(null));
    assertThrows(RuntimeException.class, () -> tender.setDescription(null));
    assertThrows(RuntimeException.class, () -> tender.setCurrencyCode(null));
    assertThrows(RuntimeException.class, () -> tender.setAttributes(null));
  }

  @Test
  public void translatedTextEqualsTest()
  {
    var ttext1 = new TranslatedText();
    var ttext2 = new TranslatedText();

    assertTrue(ttext1.equals(ttext2));
    assertTrue(ttext1.equals(ttext1));

    ttext2.setText("ciao");

    assertFalse(ttext1.equals(ttext2));
    assertFalse(ttext1.equals(null));
    assertNotEquals(ttext1.hashCode(), ttext2.hashCode());

  }

  @Test
  public void translatedTextExceptionTest()
  {
    var ttext = new TranslatedText();

    assertThrows(RuntimeException.class, () -> ttext.setLanguageCode(null));
    assertThrows(RuntimeException.class, () -> ttext.setText(null));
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

    assertFalse(uom1.equals(null));
    assertNotEquals(uom1.hashCode(), uom2.hashCode());
  }

  @Test
  public void uomExceptionTest()
  {
    var uom = new UnitOfMeasure();

    assertThrows(RuntimeException.class, () -> uom.setUom(null));
    assertThrows(RuntimeException.class, () -> uom.setDescription(null));
  }

}
