package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.domain.entities.OrderPayment;
import com.tgcs.ecp.orders.domain.entities.OrderPayments;
import com.tgcs.ecp.orders.domain.ids.CatalogId;
import com.tgcs.ecp.orders.domain.ids.ItemId;
import com.tgcs.ecp.orders.domain.ids.OrderId;
import com.tgcs.ecp.orders.domain.ids.OrderItemId;
import com.tgcs.ecp.orders.domain.ids.OrderPaymentId;
import com.tgcs.ecp.orders.domain.ids.TenderId;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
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
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@EnableAutoConfiguration
@MockBeans({
    @MockBean(ItemService.class),
    @MockBean(PriceService.class),
    @MockBean(TenderService.class)
})
@ExtendWith(SpringExtension.class)
public class OrderMapperTest
{
  private static final String itemId = "123";
  private static final String enLocale = "en";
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
  private static final OffsetDateTime dateTime = LocalDateTime.parse("2021-01-01T12:23:59.123456", DateTimeFormatter.ISO_LOCAL_DATE_TIME)
      .atZone(ZoneId.of("Europe/Rome")).toOffsetDateTime();
  private static final String user = "user";
  private static final String modelVersion = "0.0.1";
  private static final HashMap<String, Object> additional = new HashMap<>()
  {{
    put("test", "ciao");
  }};
  private static final List<String> alias = new ArrayList<>()
  {{
    add("123456");
  }};


  @MockBean
  StringIdGenerator stringIdGenerator;

  @Autowired
  OrderMapperMapstructImpl mapper;

  @BeforeEach
  public void setup()
  {
    when(stringIdGenerator.generateId()).thenReturn(UUID.randomUUID().toString());
  }

  @Test
  public void convertToDtoTest()
  {
    CatalogItem catalogItem = CatalogItem.newBuilder()
        .catalogId(new CatalogId(catalogId))
        .itemId(new ItemId(itemId))
        .description((NLSText.newBuilder().build().addTranslation(enLocale, itemDescription)))
        .depositItem(false)
        .blockedForSale(false)
        .quantityAllowed(true)
        .minimumQuantity(BigDecimal.ONE)
        .maximumQuantity(BigDecimal.TEN)
        .customerMinimumAge(18)
        .operatorMinimumAge(1)
        .aliases(alias)
        .attributes(additional)
        .build();

    Tax tax = Tax.newBuilder()
        .indicator(taxIndicator)
        .taxAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(0.2)))
        .taxGroup(taxGroup)
        .rateType(taxRateType)
        .attributes(additional)
        .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(new OrderItemId(orderItemId))
            .catalogItem(catalogItem)
            .taxes(Arrays.asList(tax))
            .quantity(BigDecimal.valueOf(2))
            .unitPrice(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(5)))
            .attributes(additional)
            .build();

    OrderItems orderItems = new OrderItems();
    orderItems.addOrderItem(orderItem);

    Tender tender = Tender.newBuilder()
        .description((NLSText.newBuilder().build().addTranslation(enLocale, tenderDescription)))
        .tenderId(new TenderId(tenderId))
        .currencyCode(currencyCode)
        .attributes(additional)
        .build();

    OrderPayment orderPayment = OrderPayment.newBuilder()
            .orderPaymentId(new OrderPaymentId(paymentId))
            .tender(tender)
            .voided(false)
            .authorizedAmount(new CurrencyAmount(Currency.getInstance(currencyCode), BigDecimal.valueOf(6)))
            .attributes(additional)
            .build();

    OrderPayments orderPayments = new OrderPayments();
    orderPayments.addPayment(orderPayment);

    Metadata metadata = Metadata.newBuilder()
        .creationTimestamp(dateTime)
        .lastModificationTimestamp(dateTime)
        .lastModificationUser(user)
        .modelVersion(modelVersion)
        .build();

    OrderTotal total = OrderTotal.newBuilder()
        .amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
        .amount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.TEN))
        .paidAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.valueOf(11)))
        .discountAmount(new CurrencyAmount(Currency.getInstance("EUR"), BigDecimal.ZERO))
        .itemCount(2)
        .build();

    var order = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .orderState(OrderStateEnum.BASKET)
            .items(orderItems)
            .payments(orderPayments)
            .metadata(metadata)
            .totals(total)
            .attributes(additional)
            .build();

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
    assertEquals(BigDecimal.TEN, totalsDto.getAmount());
    assertEquals(BigDecimal.TEN, totalsDto.getAmountWithoutTax());
    assertEquals(BigDecimal.ONE, totalsDto.getChangeDue());
    assertEquals(BigDecimal.valueOf(2), totalsDto.getItemCount());

    assertNotNull(orderDto.getItems());
    var orderItemDto = orderDto.getItems().get(0);
    assertNotNull(orderItemDto.getItem());
    assertEquals(BigDecimal.TEN, orderItemDto.getAmount());
    assertEquals(BigDecimal.TEN, orderItemDto.getAmountWithoutTax());
    assertEquals(BigDecimal.valueOf(2), orderItemDto.getQuantity());
    assertEquals(BigDecimal.valueOf(5), orderItemDto.getUnitPrice());
    assertEquals(additional, orderDto.getAttributes());

    var itemDto = orderItemDto.getItem();
    assertEquals(catalogId, itemDto.getCatalogId());
    assertEquals(itemId, itemDto.getItemId());
    assertNotNull(itemDto.getDescription().get(enLocale));
    assertEquals(enLocale, itemDto.getDescription().get(enLocale).getLanguageCode());
    assertEquals(itemDescription, itemDto.getDescription().get(enLocale).getText());
    assertFalse(itemDto.getIsDepositItem());
    assertFalse(itemDto.getBlockedForSale());
    assertTrue(itemDto.getQuantityAllowed());
    assertEquals(BigDecimal.ONE, itemDto.getMinimumQuantity());
    assertEquals(BigDecimal.TEN, itemDto.getMaximumQuantity());
    assertEquals(18, itemDto.getCustomerMinimumAge());
    assertEquals(1, itemDto.getOperatorMinimumAge());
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
    assertEquals(currencyCode, paymentDto.getAuthorizedAmount().getCurrencyCode());
    assertNotNull(paymentDto.getTender());
    assertEquals(additional, paymentDto.getAttributes());

    var tenderDto = paymentDto.getTender();
    assertEquals(tenderId, tenderDto.getTenderId());
    assertEquals(currencyCode, tenderDto.getCurrencyCode());
    assertNotNull(tenderDto.getDescription().get(enLocale));
    assertEquals(enLocale, tenderDto.getDescription().get(enLocale).getLanguageCode());
    assertEquals(tenderDescription, tenderDto.getDescription().get(enLocale).getText());
    assertEquals(additional, tenderDto.getAttributes());

  }

  @Test
  public void convertToEntityTest()
  {

    var itemDto = ItemDto.builder()
        .catalogId(catalogId)
        .itemId(itemId)
        .description(Map.of(enLocale, com.tgcs.ecp.orders.model.NLSTextDto.builder().languageCode(enLocale).text(itemDescription).build()))
        .isDepositItem(false)
        .blockedForSale(false)
        .quantityAllowed(true)
        .minimumQuantity(BigDecimal.ONE)
        .maximumQuantity(BigDecimal.TEN)
        .customerMinimumAge(18)
        .operatorMinimumAge(1)
        .priceChangeMinimumAmount(BigDecimal.ZERO)
        .priceChangeMaximumAmount(BigDecimal.ZERO)
        .attributes(additional)
        .salesUnitOfMeasure("PIECE")
        .aliases(alias)
        .build();

    var taxDto = TaxDto.builder()
        .indicator(taxIndicator)
        .taxAmount(BigDecimal.valueOf(0.2))
        .taxGroup(taxGroup)
        .rateType(taxRateType)
        .attributes(additional)
        .taxRate(BigDecimal.valueOf(0.1))
        .build();

    var orderItemDto = OrderItemDto.builder()
        .orderItemId(orderItemId)
        .item(itemDto)
        .taxes(List.of(taxDto))
        .amount(BigDecimal.TEN)
        .amountWithoutTax(BigDecimal.TEN)
        .quantity(BigDecimal.valueOf(2))
        .unitPrice(BigDecimal.valueOf(5))
        .attributes(additional)
        .build();

    var tenderDto = TenderDto.builder()
        .tenderId(tenderId)
        .description(Map.of(enLocale, com.tgcs.ecp.orders.model.NLSTextDto.builder().languageCode(enLocale).text(tenderDescription).build()))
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
        .amountWithoutTax(BigDecimal.TEN)
        .amount(BigDecimal.TEN)
        .changeDue(BigDecimal.ZERO)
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

    assertEquals(BigDecimal.TEN, totals.getAmountWithoutTax().getAmount());
    assertEquals(BigDecimal.TEN, totals.getAmount().getAmount());
    assertEquals(BigDecimal.ZERO, totals.getPaidAmount().getAmount());
    assertEquals(BigDecimal.valueOf(-10), totals.getChangeDue().getAmount());
    assertEquals(BigDecimal.ZERO, totals.getDiscountAmount().getAmount());
    assertEquals(2, totals.getItemCount());

    assertEquals(orderId, order.getId().getValue());
    assertEquals(OrderStateEnum.BASKET, order.getOrderState());

    var orderItem = order.getItems().getItemById(new OrderItemId(orderItemId));

    assertNotNull(orderItem.getItem());
    assertEquals(BigDecimal.TEN, orderItem.getAmount().getAmount());
    assertEquals(BigDecimal.TEN, orderItem.getAmountWithoutTax().getAmount());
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
    assertEquals(catalogId, catalogItem.getCatalogId().getValue());
    assertEquals(itemId, catalogItem.getItemId().getValue());
    assertNotNull(catalogItem.getDescription().getText(enLocale));
    assertEquals(enLocale, catalogItem.getDescription().getTranslations().get(enLocale).getLocale());
    assertEquals(itemDescription, catalogItem.getDescription().getText(enLocale));
    assertEquals(itemDescription, catalogItem.getDescription().getTranslations().get(enLocale).getText());
    assertFalse(catalogItem.isDepositItem());
    assertFalse(catalogItem.isBlockedForSale());
    assertTrue(catalogItem.isQuantityAllowed());
    assertEquals(BigDecimal.ONE, catalogItem.getMinimumQuantity());
    assertEquals(BigDecimal.TEN, catalogItem.getMaximumQuantity());
    assertEquals(BigDecimal.ZERO, catalogItem.getPriceChangeMinimumAmount().getAmount());
    assertEquals(BigDecimal.ZERO, catalogItem.getPriceChangeMaximumAmount().getAmount());
    assertEquals(18, catalogItem.getCustomerMinimumAge());
    assertEquals(1, catalogItem.getOperatorMinimumAge());
    assertEquals(additional, catalogItem.getAttributes());
    assertEquals(alias, catalogItem.getAliases());

    var orderPayments = order.getPayments();
    assertNotNull(orderPayments.getPaymentById(new OrderPaymentId(paymentId)));
    var orderPayment = orderPayments.getPaymentById(new OrderPaymentId(paymentId));
    assertEquals(paymentId, orderPayment.getId().getValue());
    assertFalse(orderPayment.isVoided());
    assertEquals(BigDecimal.valueOf(6), orderPayment.getAuthorizedAmount().getAmount());
    assertNotNull(orderPayment.getTender());
    assertEquals(additional, orderPayment.getAttributes());

    var tender = orderPayment.getTender();
    assertEquals(tenderId, tender.getTenderId().getValue());
    assertEquals(currencyCode, tender.getCurrencyCode());
    assertNotNull(tender.getDescription().getText(enLocale));
    assertEquals(enLocale, catalogItem.getDescription().getTranslations().get(enLocale).getLocale());
    assertEquals(tenderDescription, tender.getDescription().getText(enLocale));
    assertEquals(tenderDescription, tender.getDescription().getTranslations().get(enLocale).getText());
    assertEquals(additional, tender.getAttributes());
  }

  @Test
  public void mapperEnumToDtoTest()
  {
    var order = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .orderState(OrderStateEnum.SUBMITTED)
            .build();

    var orderDto = mapper.convertToDto(order);
    assertNotNull(orderDto);
    assertEquals(OrderDto.OrderStateEnum.SUBMITTED, orderDto.getOrderState());

    order = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .orderState(OrderStateEnum.CANCELLED)
            .build();

    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.CANCELLED, orderDto.getOrderState());

    order = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .orderState(OrderStateEnum.CHECKOUT)
            .build();

    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.CHECKOUT, orderDto.getOrderState());

    order = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .orderState(OrderStateEnum.EXPIRED)
            .build();

    orderDto = mapper.convertToDto(order);
    assertEquals(OrderDto.OrderStateEnum.EXPIRED, orderDto.getOrderState());

    order = Order.newBuilder()
            .orderId(new OrderId(orderId))
            .orderState(OrderStateEnum.COMPLETED)
            .build();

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
}
