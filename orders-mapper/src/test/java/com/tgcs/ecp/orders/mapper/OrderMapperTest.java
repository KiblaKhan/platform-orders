package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.valueobjects.CatalogItem;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.domain.valueobjects.Metadata;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.OrderStateEnum;
import com.tgcs.ecp.orders.domain.valueobjects.OrderTotal;
import com.tgcs.ecp.orders.domain.valueobjects.Tax;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.mapper.mapstruct.OrderMapperMapstructImpl;
import com.tgcs.ecp.orders.model.CurrencyAmountDto;
import com.tgcs.ecp.orders.model.ItemDto;
import com.tgcs.ecp.orders.model.OrderDto;
import com.tgcs.ecp.orders.model.OrderItemDto;
import com.tgcs.ecp.orders.model.OrderPaymentDto;
import com.tgcs.ecp.orders.model.TaxDto;
import com.tgcs.ecp.orders.model.TenderDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
public class OrderMapperTest
{
  @Autowired
  OrderMapperMapstructImpl mapper;


  private static final String itemId = "123";
  private static final String languageCode = "en";
  private static final String itemDescription = "This is a test item";
  private static final String catalogId = "456";
  private static final String orderId = "66";
  private static final String orderItemId = "666";
  private static final String tenderDescription = "Dinero de ECP";
  private static final String paymentId = "42";
  private static final String tenderId = "39";
  private static final String currencyCode = "MAD";
  private static final String taxIndicator = "countryDefault";
  private static final String taxGroup = "groupOne";
  private static final String taxRateType = "taxRateTipo1";
  private static final OffsetDateTime dateTime = LocalDateTime.parse("2021-01-01T12:23:59.123456",DateTimeFormatter.ISO_LOCAL_DATE_TIME)
          .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();
  private static final String user = "user";
  private static final String modelVersion = "0.0.1";
  private static final HashMap<String, Object> additional =  new HashMap<>(){{put("test", "ciao");}};
  private static final List<String> alias = new ArrayList<>(){{add("123456");}};


  @Test
  public void convertToDtoTest()
  {
    CatalogItem catalogItem = new CatalogItem();
    catalogItem.setCatalogId(catalogId);
    catalogItem.setItemId(itemId);
    catalogItem.setDescription((new NLSText().addTranslation(languageCode,itemDescription)));
    catalogItem.setDepositItem(false);
    catalogItem.setBlockedForSale(false);
    catalogItem.setQuantityAllowed(true);
    catalogItem.setMinimumQuantity(BigDecimal.ONE);
    catalogItem.setMaximumQuantity(BigDecimal.TEN);
    catalogItem.setCustomerMinimumAge(BigDecimal.valueOf(18));
    catalogItem.setOperatorMinimumAge(BigDecimal.ONE);
    catalogItem.setAliases(alias);
    catalogItem.setAttributes(additional);

    Tax tax = new Tax();
    tax.setIndicator(taxIndicator);
    tax.setTaxAmount(new CurrencyAmount().setAmount(BigDecimal.valueOf(0.2)));
    tax.setTaxGroup(taxGroup);
    tax.setRateType(taxRateType);
    tax.setAttributes(additional);

    OrderItem orderItem = new OrderItem(new OrderItemId(orderItemId));
    orderItem.setItem(catalogItem);
    orderItem.setTaxes(List.of(tax));
    orderItem.setNetAmount(new CurrencyAmount().setAmount(BigDecimal.TEN));
    orderItem.setGrossAmount(new CurrencyAmount().setAmount(BigDecimal.TEN));
    orderItem.setQuantity(BigDecimal.valueOf(2));
    orderItem.setUnitPrice(new CurrencyAmount().setAmount(BigDecimal.valueOf(5)));
    orderItem.setAttributes(additional);

    Tender tender = new Tender();
    tender.setDescription((new NLSText().addTranslation(languageCode,tenderDescription)));
    tender.setTenderId(tenderId);
    tender.setCurrencyCode(currencyCode);
    tender.setAttributes(additional);

    OrderPayment orderPayment = new OrderPayment(new OrderPaymentId(paymentId));
    orderPayment.setTender(tender);
    orderPayment.setVoided(false);
    orderPayment.setAuthorizedAmount(new CurrencyAmount().setAmount(BigDecimal.valueOf(6)).setCurrency(Currency.getInstance(currencyCode)));
    orderPayment.setAttributes(additional);

    Metadata metadata = new Metadata();
    metadata.setCreationTimestamp(dateTime);
    metadata.setLastModificationTimestamp(dateTime);
    metadata.setLastModificationUser(user);
    metadata.setModelVersion(modelVersion);

    OrderTotal total = new OrderTotal();
    total.setGrossAmount(new CurrencyAmount().setAmount(BigDecimal.TEN));
    total.setNetAmount(new CurrencyAmount().setAmount(BigDecimal.TEN));
    total.setDiscountAmount(new CurrencyAmount().setAmount(BigDecimal.ZERO));
    total.setItemCount(2);

    Order order = new Order(new OrderId(orderId));
    order.setOrderState(OrderStateEnum.BASKET);
    order.setItems(List.of(orderItem));
    order.setPayments(List.of(orderPayment));
    order.setMetadata(metadata);
    order.setTotals(total);
    order.setAttributes(additional);

    var orderDto = mapper.convertToDto(order);

    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(OrderDto.OrderStateEnum.BASKET, orderDto.getOrderState());
    assertEquals(additional, orderDto.getAttributes());

    assertNotNull(orderDto.getMetadata());
    var metadataDto = orderDto.getMetadata();
    assertEquals(1, metadataDto.getEntityVersion());
    assertEquals(dateTime, metadataDto.getCreationTimestamp());
    assertEquals(dateTime, metadataDto.getLastModificationTimestamp());
    assertEquals(user, metadataDto.getLastModificationUser());
    assertEquals(modelVersion, metadataDto.getModelVersion());

    assertNotNull(orderDto.getTotals());
    var totalsDto = orderDto.getTotals();
    assertEquals(BigDecimal.ZERO, totalsDto.getDiscountAmount());
    assertEquals(BigDecimal.TEN, totalsDto.getNetAmount());
    assertEquals(BigDecimal.TEN, totalsDto.getGrossAmount());
    assertEquals(BigDecimal.valueOf(2),totalsDto.getItemCount());

    assertNotNull(orderDto.getItems());
    var orderItemDto = orderDto.getItems().get(0);
    assertNotNull(orderItemDto.getItem());
    assertEquals(BigDecimal.TEN, orderItemDto.getNetAmount());
    assertEquals(BigDecimal.TEN, orderItemDto.getGrossAmount());
    assertEquals(BigDecimal.valueOf(2), orderItemDto.getQuantity());
    assertEquals(BigDecimal.valueOf(5), orderItemDto.getUnitPrice());
    assertEquals(additional, orderDto.getAttributes());

    var itemDto = orderItemDto.getItem();
    assertEquals(catalogId, itemDto.getCatalogId());
    assertEquals(itemId, itemDto.getItemId());
    assertNotNull(itemDto.getDescription().get(0));
    assertEquals(languageCode, itemDto.getDescription().get(0).getLanguageCode());
    assertEquals(itemDescription, itemDto.getDescription().get(0).getText());
    assertFalse(itemDto.getIsDepositItem());
    assertFalse(itemDto.getBlockedForSale());
    assertTrue(itemDto.getQuantityAllowed());
    assertEquals(BigDecimal.ONE, itemDto.getMinimumQuantity());
    assertEquals(BigDecimal.TEN, itemDto.getMaximumQuantity());
    assertEquals(BigDecimal.valueOf(18), itemDto.getCustomerMinimumAge());
    assertEquals(BigDecimal.ONE, itemDto.getOperatorMinimumAge());
    assertEquals(additional, itemDto.getAttributes());
    assertEquals(alias, itemDto.getAliases());

    assertNotNull(orderItemDto.getTaxes().get(0));
    var taxDto = orderItemDto.getTaxes().get(0);
    assertEquals(taxIndicator, taxDto.getIndicator());
    assertEquals(BigDecimal.valueOf(0.2), taxDto.getTaxAmount());
    assertEquals(taxGroup, taxDto.getTaxGroup());
    assertEquals(taxRateType, taxDto.getRateType());
    assertEquals(additional, taxDto.getAttributes());

    assertNotNull(orderDto.getPayments());
    var orderPaymentsDto = orderDto.getPayments();
    assertNotNull(orderPaymentsDto.get(0));
    var paymentDto = orderPaymentsDto.get(0);
    assertEquals(paymentId, paymentDto.getOrderPaymentId());
    assertFalse(paymentDto.getVoided());
    assertEquals(BigDecimal.valueOf(6), paymentDto.getAuthorizedAmount().getAmount());
    assertEquals("EUR", paymentDto.getAuthorizedAmount().getCurrencyCode());
    assertNotNull(paymentDto.getTender());
    assertEquals(additional, paymentDto.getAttributes());

    var tenderDto = paymentDto.getTender();
    assertEquals(tenderId, tenderDto.getTenderId());
    assertEquals(currencyCode, tenderDto.getCurrencyCode());
    assertNotNull(tenderDto.getDescription().get(0));
    assertEquals(languageCode, tenderDto.getDescription().get(0).getLanguageCode());
    assertEquals(tenderDescription, tenderDto.getDescription().get(0).getText());
    assertEquals(additional, tenderDto.getAttributes());

  }

  @Test
  public void convertToEntityTest()
  {

    var itemDto = ItemDto.builder()
            .catalogId(catalogId)
            .itemId(itemId)
            .description(List.of(com.tgcs.ecp.orders.model.NLSTextDto.builder().languageCode(languageCode).text(itemDescription).build()))
            .isDepositItem(false)
            .blockedForSale(false)
            .quantityAllowed(true)
            .minimumQuantity(BigDecimal.ONE)
            .maximumQuantity(BigDecimal.TEN)
            .customerMinimumAge(BigDecimal.valueOf(18))
            .operatorMinimumAge(BigDecimal.ONE)
            .attributes(additional)
            .aliases(alias)
            .build();

    var taxDto = TaxDto.builder()
            .indicator(taxIndicator)
            .taxAmount(BigDecimal.valueOf(0.2))
            .taxGroup(taxGroup)
            .rateType(taxRateType)
            .attributes(additional)
            .build();

    var orderItemDto = OrderItemDto.builder()
            .orderItemId(orderItemId)
            .item(itemDto)
            .taxes(List.of(taxDto))
            .netAmount(BigDecimal.TEN)
            .grossAmount(BigDecimal.TEN)
            .quantity(BigDecimal.valueOf(2))
            .unitPrice(BigDecimal.valueOf(5))
            .attributes(additional)
            .build();

    var tenderDto = TenderDto.builder()
            .tenderId(tenderId)
            .description(List.of(com.tgcs.ecp.orders.model.NLSTextDto.builder().languageCode(languageCode).text(tenderDescription).build()))
            .currencyCode(currencyCode)
            .attributes(additional)
            .build();

    var paymentDto = OrderPaymentDto.builder()
            .orderPaymentId(paymentId)
            .tender(tenderDto)
            .voided(false)
            .authorizedAmount(CurrencyAmountDto.builder().amount(BigDecimal.valueOf(6)).currencyCode(currencyCode).build())
            .attributes(additional)
            .build();

    var metadataDto = com.tgcs.ecp.orders.model.MetadataDto.builder()
            .entityVersion(2)
            .modelVersion(modelVersion)
            .creationTimestamp(dateTime)
            .lastModificationTimestamp(dateTime)
            .lastModificationUser(user)
            .build();

    var totalsDto = com.tgcs.ecp.orders.model.OrderTotalDto.builder()
            .grossAmount(BigDecimal.TEN)
            .netAmount(BigDecimal.TEN)
            .discountAmount(BigDecimal.ZERO)
            .itemCount(BigDecimal.valueOf(2))
            .build();

    var orderDto = OrderDto.builder()
            .orderId(orderId)
            .orderState(OrderDto.OrderStateEnum.BASKET)
            .items(List.of(orderItemDto))
            .payments(List.of(paymentDto))
            .metadata(metadataDto)
            .totals(totalsDto)
            .attributes(additional)
            .build();

    var order = mapper.convertToEntity(orderDto);

    assertNotNull(order.getItems());
    assertNotNull(order.getPayments());
    assertEquals(additional, order.getAttributes());

    var metadata = order.getMetadata();

    assertEquals(2, metadata.getEntityVersion());
    assertEquals(modelVersion, metadata.getModelVersion());
    assertEquals(dateTime, metadata.getCreationTimestamp());
    assertEquals(dateTime, metadata.getLastModificationTimestamp());
    assertEquals(user, metadata.getLastModificationUser());

    var totals = order.getTotals();

    assertEquals(BigDecimal.TEN, totals.getGrossAmount().getAmount());
    assertEquals(BigDecimal.TEN, totals.getNetAmount().getAmount());
    assertEquals(BigDecimal.ZERO, totals.getDiscountAmount().getAmount());
    assertEquals(2, totals.getItemCount());

    assertEquals(orderId, order.getId().getValue());
    assertEquals(OrderStateEnum.BASKET, order.getOrderState());

    var orderItem = order.getItems().get(0);

    assertNotNull(orderItem.getItem());
    assertEquals(BigDecimal.TEN, orderItem.getNetAmount().getAmount());
    assertEquals(BigDecimal.TEN, orderItem.getGrossAmount().getAmount());
    assertEquals(BigDecimal.valueOf(2), orderItem.getQuantity());
    assertEquals(BigDecimal.valueOf(5), orderItem.getUnitPrice().getAmount());
    assertEquals(additional, orderItem.getAttributes());

    assertNotNull(orderItem.getTaxes().get(0));
    var orderItemTax = orderItem.getTaxes().get(0);
    assertEquals(taxIndicator, orderItemTax.getIndicator());
    assertEquals(BigDecimal.valueOf(0.2), orderItemTax.getTaxAmount().getAmount());
    assertEquals(taxGroup, orderItemTax.getTaxGroup());
    assertEquals(taxRateType, orderItemTax.getRateType());
    assertEquals(additional, orderItemTax.getAttributes());

    var catalogItem = orderItem.getItem();
    assertEquals(catalogId, catalogItem.getCatalogId());
    assertEquals(itemId, catalogItem.getItemId());
    assertNotNull(catalogItem.getDescription().getText(languageCode));
    assertEquals(languageCode, catalogItem.getDescription().getTranslations().get(0).getLanguageCode());
    assertEquals(itemDescription, catalogItem.getDescription().getText(languageCode));
    assertEquals(itemDescription, catalogItem.getDescription().getTranslations().get(0).getText());
    assertFalse(catalogItem.isDepositItem());
    assertFalse(catalogItem.isBlockedForSale());
    assertTrue(catalogItem.isQuantityAllowed());
    assertEquals(BigDecimal.ONE, catalogItem.getMinimumQuantity());
    assertEquals(BigDecimal.TEN, catalogItem.getMaximumQuantity());
    assertEquals(BigDecimal.valueOf(18), catalogItem.getCustomerMinimumAge());
    assertEquals(BigDecimal.ONE, catalogItem.getOperatorMinimumAge());
    assertEquals(additional, catalogItem.getAttributes());
    assertEquals(alias, catalogItem.getAliases());

    var orderPayments = order.getPayments();
    assertNotNull(orderPayments.get(0));
    var orderPayment = orderPayments.get(0);
    assertEquals(paymentId, orderPayment.getId().getValue());
    assertFalse(orderPayment.isVoided());
    assertEquals(BigDecimal.valueOf(6), orderPayment.getAuthorizedAmount().getAmount());
    assertNotNull(orderPayment.getTender());
    assertEquals(additional, orderPayment.getAttributes());

    var tender = orderPayment.getTender();
    assertEquals(tenderId, tender.getTenderId());
    assertEquals(currencyCode, tender.getCurrencyCode());
    assertNotNull(tender.getDescription().getText(languageCode));
    assertEquals(languageCode, catalogItem.getDescription().getTranslations().get(0).getLanguageCode());
    assertEquals(tenderDescription, tender.getDescription().getText(languageCode));
    assertEquals(tenderDescription, tender.getDescription().getTranslations().get(0).getText());
    assertEquals(additional, tender.getAttributes());
  }

  @Test
  public void mapperEnumToDtoTest()
  {
    Order order = new Order(new OrderId(orderId));
    order.setOrderState(OrderStateEnum.SUBMITTED);
    var orderDto = mapper.convertToDto(order);
    assertNotNull(orderDto);
    assertEquals(OrderDto.OrderStateEnum.SUBMITTED, orderDto.getOrderState());

    order.setOrderState(OrderStateEnum.CANCELLED);
    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.CANCELLED, orderDto.getOrderState());

    order.setOrderState(OrderStateEnum.CHECKOUT);
    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.CHECKOUT, orderDto.getOrderState());

    order.setOrderState(OrderStateEnum.EXPIRED);
    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.EXPIRED, orderDto.getOrderState());

    order.setOrderState(OrderStateEnum.COMPLETED);
    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.COMPLETED, orderDto.getOrderState());
  }

  @Test
  public void mapperEnumToEntityTest()
  {
    OrderDto orderDto = OrderDto.builder().orderId(orderId).build();
    orderDto.setOrderState(OrderDto.OrderStateEnum.SUBMITTED);
    var order = mapper.convertToEntity(orderDto);
    assertNotNull(order);
    assertEquals(OrderStateEnum.SUBMITTED, order.getOrderState());

    orderDto.setOrderState(OrderDto.OrderStateEnum.CANCELLED);
    order = mapper.convertToEntity(orderDto);
    assertEquals(OrderStateEnum.CANCELLED, order.getOrderState());

    orderDto.setOrderState(OrderDto.OrderStateEnum.CHECKOUT);
    order = mapper.convertToEntity(orderDto);
    assertEquals(OrderStateEnum.CHECKOUT, order.getOrderState());

    orderDto.setOrderState(OrderDto.OrderStateEnum.EXPIRED);
    order = mapper.convertToEntity(orderDto);
    assertEquals(OrderStateEnum.EXPIRED, order.getOrderState());

    orderDto.setOrderState(OrderDto.OrderStateEnum.COMPLETED);
    order = mapper.convertToEntity(orderDto);
    assertEquals(OrderStateEnum.COMPLETED, order.getOrderState());
  }

  @Test
  public void mapperInternalsTest()
  {
    CatalogItem catalogItem = new CatalogItem()
            .setCatalogId(null)
            .setItemId(null)
            .setAliases(null)
            .setCustomerMinimumAge(null)
            .setOperatorMinimumAge(null)
            .setDescription(null)
            .setLinkedItems(null)
            .setMaximumQuantity(null)
            .setMinimumQuantity(null)
            .setSalesUnitOfMeasure(null);

    var itemDto = mapper.itemToItemDto(catalogItem);
    assertNotNull(itemDto);

    OrderItem orderItem = new OrderItem(new OrderItemId(orderItemId));
    orderItem.setItem(null);
    orderItem.setTaxes(null);
    orderItem.setNetAmount(null);
    orderItem.setGrossAmount(null);
    orderItem.setQuantity(null);
    orderItem.setUnitPrice(null);
    orderItem.setAttributes(additional);

    var orderItemDto = mapper.convertToDto(orderItem);
    assertNotNull(orderItemDto);

    Tender tender = new Tender();
    tender.setDescription(null);
    tender.setTenderId(null);
    tender.setCurrencyCode(null);
    tender.setAttributes(additional);

    OrderPayment orderPayment = new OrderPayment(new OrderPaymentId(paymentId));
    orderPayment.setTender(tender);
    orderPayment.setAuthorizedAmount(null);
    orderPayment.setAttributes(additional);

    var orderPaymentDto = mapper.convertToDto(orderPayment);
    assertNotNull(orderPaymentDto);

    Metadata metadata = new Metadata();
    metadata.setCreationTimestamp(null);
    metadata.setLastModificationTimestamp(null);
    metadata.setLastModificationUser(null);
    metadata.setModelVersion(null);

    OrderTotal total = new OrderTotal()
            .setGrossAmount(null)
            .setNetAmount(null)
            .setDiscountAmount(null);

    Order order = new Order(new OrderId(orderId))
            .setItems(List.of(orderItem))
            .setPayments(List.of(orderPayment))
            .setMetadata(null)
            .setTotals(null)
            .setAttributes(additional);

    var orderDto = mapper.convertToDto(order);
    assertNotNull(orderDto);

    order = new Order(new OrderId(orderId))
            .setItems(null)
            .setPayments(null)
            .setMetadata(null)
            .setTotals(null)
            .setAttributes(additional);

    orderDto = mapper.convertToDto(order);
    assertNotNull(orderDto);

  }

  @Test
  public void mapStructNullCheckTest()
  {
    Order order = null;
    var orderDto = mapper.convertToDto(order);
    assertNull(orderDto);
    order = mapper.convertToEntity(orderDto);
    assertNull(order);

    OrderItem orderItem = null;
    var orderItemDto = mapper.convertToDto(orderItem);
    assertNull(orderItemDto);
    orderItem = mapper.convertToEntity(orderItemDto);
    assertNull(orderItem);

    OrderPayment orderPayment = null;
    var orderPaymentDto = mapper.convertToDto(orderPayment);
    assertNull(orderPaymentDto);
    orderPayment = mapper.convertToEntity(orderPaymentDto);
    assertNull(orderPayment);

    ItemDto itemDto = null;
    var catalogItem = mapper.itemDtoToItem(itemDto);
    assertNull(catalogItem);
    itemDto = mapper.itemToItemDto(catalogItem);
    assertNull(itemDto);

    List<Tax> taxes = null;
    OrderItem itemNullTaxes = new OrderItem(new OrderItemId(orderItemId)).setTaxes(taxes);

    var orderItemNullTaxesDto = mapper.convertToDto(itemNullTaxes);
    assertNull(orderItemNullTaxesDto.getTaxes());
    itemNullTaxes = mapper.convertToEntity(orderItemNullTaxesDto);
    assertNull(itemNullTaxes.getTaxes());

  }
}
